(ns som.km.lambda
  "Registered Clojure functions at the four Knowledge Machine call sites.

  A .km name is looked up in :km-functions on the query. The registry
  is not part of the knowledge base, and this namespace does not write
  it. #'(LAMBDA ...) stays data. The interpreter, the slot reader, and
  unification pass km-int in. This namespace does not require them.

  km0, km-unique0, km, and km-unique are available only while one of
  those functions is running. The dynamic binding is stack-scoped
  because the function's parameter list is the KM argument list and
  cannot take the knowledge base as an extra argument. load-kb binds
  *ignore-lisp?* while it evaluates a file form, so an unregistered
  Lisp list is ignored instead of recorded."
  (:require [som.km.errors :as errors]
            [som.km.frame :as frame]
            [som.km.kbutils :as kb]
            [som.km.print :as print]
            [som.km.term :as term]
            [som.km.utils :as utils]))

(def ^:private ^:dynamic *running*
  "The knowledge base, query, interpreter, and Self frame of one call.

  Nil outside a registered function. The state is a volatile so a
  callback can put the returned knowledge base back for the next
  callback. The outer binding returns when the inner call returns."
  nil)

(def ^{:dynamic true
       :doc "When true, a Lisp function list is not an error and is not called.

  load-kb binds this while it evaluates one file form. A query leaves
  it false, so the same form still records that it is not a registered
  Clojure function. The result carries :lisp-ignored. A constraint that
  reached the form is skipped, and the values stay."}
  *ignore-lisp?*
  false)

(def ^:private zero-arg-return
  "In call to external Lisp procedure%n  %s%nLisp procedure should return a list of fully evaluated KM objects (e.g.,%ninstances, or :seq/:bag/:pair of instances), but instead returned:%n   %s")

(def ^:private infix-return
  "In call to external Lisp procedure%n(%s %s %s)%nLisp procedure should return one/a list of fully evaluated KM objects (e.g.,%ninstances, or :seq/:bag/:pair of instances), but instead returned:%n   %s")

(def ^:private infix-not-function
  "The specified implementation of infix operator %s is not a Lisp function! (missing \"#'\" prefix?)%nThe specified implementation was: %s")

(def ^:private aggregation-missing
  "No aggregation-function definition given for the Aggregation-Slot %s!")

(def ^:private aggregation-unquoted
  "Function definition for Aggregation-Slot %s should be a%nquoted function (eg. \"(sum has (aggregation-function ('#'+)))\"")

(def ^:private aggregation-not-function
  "Function definition for Aggregation-Slot %s should be%na function! (eg. \"(sum has (aggregation-function ('#'+)))\"")

(defn- refused?
  [state]
  (= "not-ported" (:error state)))

(defn- shown
  [value]
  (try
    (print/km-format value)
    (catch Exception _
      (str value))))

(defn- nth-el
  [value n]
  (loop [value value
         n n]
    (cond
      (or (nil? value) (not (term/cons? value))) nil
      (zero? n) (term/car value)
      :else (recur (term/cdr value) (dec n)))))

(defn- registry
  [state]
  (let [registered (get-in state [:query :km-functions])]
    (if (map? registered) registered {})))

(defn- user-error
  [state template & args]
  (apply errors/report-error state :user-error template args))

(defn- slot-self
  "The frame of a (the slot of frame) target. Any other target has none."
  [state]
  (let [target (:target state)
        instance (nth-el target 3)]
    (when (and (utils/eql? (nth-el target 0) (symbol "the"))
               (utils/eql? (nth-el target 2) (symbol "of"))
               (term/km-symbol? instance))
      instance)))

(defn- every-evaluated?
  [values]
  (loop [values values]
    (cond
      (nil? values) true
      (term/cons? values)
      (and (kb/fully-evaluated? (term/car values))
           (recur (term/cdr values)))
      :else false)))

(defn- checked-return
  "listify raw and require every element fully evaluated.

  A bad return records template. :value is nil in that case. raw is the
  primary return, before listify."
  [state raw template & args]
  (let [listed (utils/listify raw)]
    (if (every-evaluated? listed)
      (assoc state :value listed)
      (-> (apply user-error state template args)
          (assoc :value nil)))))

(defn- host-failed
  [state name thrown]
  (-> (user-error state "Clojure function %s failed: %s"
                  name
                  (str (or (ex-message thrown) "")))
      (assoc :value nil :lambda-value nil :host-failed true)))

(defn- apply-host
  "Call f with args while callbacks see this state.

  The returned state keeps callback updates. :lambda-value is the
  primary return. An exception is a user error and :host-failed is set.
  An abort is rethrown."
  [state f args name self km-int]
  (let [box (volatile! (dissoc state :lambda-value :filter-known? :host-failed))]
    (binding [*running* {:state box :km-int km-int :self self}]
      (try
        (let [returned (apply f args)]
          (assoc @box :lambda-value returned))
        (catch clojure.lang.ExceptionInfo thrown
          (if (errors/abort-exception? thrown)
            (throw thrown)
            (host-failed @box name thrown)))
        (catch Exception thrown
          (host-failed @box name thrown))))))

(defn- clean
  [state]
  (dissoc state :lambda-value :filter-known? :host-failed))

(defn- running
  [label]
  (or *running*
      (throw (ex-info (str label " is only available while a KM function is running.")
                      {}))))

(defn- unique-value
  "One value of expr, matching km-unique-int.

  Several values record the KM error and keep the first. No value in
  :error mode records the KM error. No value in :fail mode is nil."
  [state expr km-int fail-mode]
  (let [fail-mode (if (keyword? fail-mode) fail-mode :fail)
        found (km-int state expr :fail-mode fail-mode)]
    (cond
      (refused? found) found
      (term/singleton? (:value found))
      (assoc found :value (term/car (:value found)))
      (some? (:value found))
      (-> (user-error found
                      "Expression %s was expected to return a single value,%nbut it returned multiple values %s!%nJust taking the first...(%s) "
                      (shown expr)
                      (shown (:value found))
                      (shown (term/car (:value found))))
          (assoc :value (term/car (:value found))))
      (= fail-mode :error)
      (user-error found "Expression %s didn't return a value!" (shown expr))
      :else found)))

(defn- reenter
  [label expr unique? fail-mode]
  (let [ctx (running label)
        state @(:state ctx)
        self (:self ctx)
        expr (if (some? self) (frame/bind-self expr self) expr)
        km-int (:km-int ctx)
        result (if unique?
                 (unique-value state expr km-int fail-mode)
                 (km-int state expr :fail-mode (if (keyword? fail-mode) fail-mode :fail)))]
    (vreset! (:state ctx) (dissoc result :lambda-value :filter-known? :host-failed))
    (:value result)))

(defn current-state
  "The knowledge base and query of the running function, or nil.

  The map is the interpreter state the next callback will see."
  []
  (when-let [box (:state *running*)]
    @box))

(defn km0
  "The answer list of expr on the running function's knowledge base.

  The goal stack, the situation, and the inference counters stay in
  place. Self in expr is replaced with the frame of the slot read.
  Throws when no KM function is running."
  [expr & {:keys [fail-mode]}]
  (reenter "km0" expr false fail-mode))

(defn km
  "The answer list of expr. While a query is running this is km0.

  A top-level evaluate still resets before the query that reached the
  function. Throws when no KM function is running."
  [expr & {:keys [fail-mode]}]
  (reenter "km" expr false fail-mode))

(defn km-unique0
  "The one value of expr on the running function's knowledge base.

  Several values record the KM error and keep the first. No value in
  :error mode records the KM error. No value in :fail mode is nil.
  Self in expr is replaced. Throws when no KM function is running."
  [expr & {:keys [fail-mode]}]
  (reenter "km-unique0" expr true fail-mode))

(defn km-unique
  "The one value of expr. While a query is running this is km-unique0.

  Throws when no KM function is running."
  [expr & {:keys [fail-mode]}]
  (reenter "km-unique" expr true fail-mode))

(defn- registered-fn
  "The Clojure function stored under the symbol name, or a failure map.

  A list is Lisp source and is not called. During load-kb that list
  records nothing and returns no value, and :lisp-ignored is set. A
  missing name records No Clojure function. A stored value that is not
  a function fails with :not-fn and leaves the error to the call site."
  [state form]
  (cond
    (term/km-symbol? form)
    (let [key (term/symbol-name form)
          registered (registry state)]
      (if (contains? registered key)
        (let [f (get registered key)]
          (if (fn? f)
            {:ok true :fn f :name key}
            {:ok false :not-fn true :name key :stored f}))
        {:ok false
         :state (assoc (user-error state "No Clojure function %s." key) :value nil)}))
    (term/cons? form)
    (if *ignore-lisp?*
      {:ok false
       :state (assoc state :value nil :lisp-ignored true)}
      {:ok false
       :state (assoc (user-error state
                                 "Lisp code %s is not a registered Clojure function."
                                 (shown form))
                     :value nil)})
    :else
    {:ok false
     :state (assoc (user-error state "No Clojure function %s." (shown form))
                   :value nil)}))

(defn funcall-zero
  "Call the Clojure function named by a zero-argument (function NAME).

  :value is the listified return when every element is fully evaluated.
  A Lisp list, a missing name, a value that is not a function, or a bad
  return records a user error and :value is nil. During load-kb a Lisp
  list records nothing, :value is nil, and :lisp-ignored is set. Self
  is the frame of the slot read, for callbacks only."
  [state lispcode km-int]
  (let [found (registered-fn state lispcode)]
    (clean
     (cond
       (:state found) (:state found)
       (:not-fn found)
       (assoc (user-error state "Clojure function %s failed: not a function."
                          (:name found))
              :value nil)
       :else
       (let [called (apply-host state (:fn found) [] (:name found)
                                (slot-self state) km-int)]
         (if (:host-failed called)
           (assoc called :value nil)
           (checked-return called (:lambda-value called) zero-arg-return
                           (shown lispcode)
                           (shown (:lambda-value called)))))))))

(defn- function-designator
  "The (function NAME) inside a quoted aggregation-function.

  A registered Clojure function is :ok. Anything else is not a function,
  including a Lisp lambda list and a name that is not registered."
  [state form]
  (let [name (when (and (term/pair? form)
                        (utils/eql? (term/car form) (symbol "function")))
               (nth-el form 1))]
    (when (term/km-symbol? name)
      (let [key (term/symbol-name name)
            f (get (registry state) key)]
        (when (fn? f)
          {:ok true :fn f :name key})))))

(defn aggregate-values
  "Apply a quoted aggregation-function to frames as one argument.

  The result is a one-element list. This path does not listify and does
  not test fully-evaluated?. A missing, unquoted, or non-function
  definition records the KM error and names slot."
  [state frames slot km-int]
  (let [found (unique-value state
                            (term/km-list (symbol "the")
                                          (symbol "aggregation-function")
                                          (symbol "of")
                                          slot)
                            km-int
                            :fail)
        slot-name (shown slot)]
    (clean
     (cond
       (refused? found) found
       (nil? (:value found))
       (assoc (user-error found aggregation-missing slot-name) :value nil)
       (not (utils/quote? (:value found)))
       (assoc (user-error found aggregation-unquoted slot-name) :value nil)
       :else
       (if-let [designator (function-designator found (nth-el (:value found) 1))]
         (let [called (apply-host found (:fn designator) [frames] (:name designator)
                                  (slot-self found) km-int)]
           (if (:host-failed called)
             (assoc called :value nil)
             (assoc called :value (term/km-list (:lambda-value called)))))
         (assoc (user-error found aggregation-not-function slot-name) :value nil))))))

(defn infix
  "Apply a registered infix name to the two evaluated sides.

  Nil when the middle symbol is not in the registry, so the path stays
  a KM syntax error. A registered value that is not a Clojure function
  records the missing-#' error. The return uses listify and the
  fully-evaluated check."
  [state path km-int]
  (when (and (term/triple? path) (term/km-symbol? (nth-el path 1)))
    (let [op (nth-el path 1)
          key (term/symbol-name op)
          registered (registry state)]
      (when (contains? registered key)
        (let [f (get registered key)]
          (clean
           (if-not (fn? f)
             (assoc (user-error state infix-not-function (shown op) (shown f))
                    :value nil)
             (let [left (km-int state (nth-el path 0))
                   right (if (refused? left)
                           left
                           (km-int left (nth-el path 2)))]
               (if (refused? right)
                 right
                 (let [x (kb/vals-to-val (:value left))
                       y (kb/vals-to-val (:value right))
                       called (apply-host right f [x y] key (slot-self right) km-int)]
                   (if (:host-failed called)
                     (assoc called :value nil)
                     (checked-return called (:lambda-value called) infix-return
                                     (shown op) (shown x) (shown y)
                                     (shown (:lambda-value called))))))))))))))

(defn- dropped-values
  [original kept]
  (loop [original original
         acc []]
    (cond
      (nil? original) (term/build-list acc nil)
      (not (term/cons? original)) (term/build-list acc nil)
      (utils/member? (term/car original) kept)
      (recur (term/cdr original) acc)
      :else (recur (term/cdr original) (conj acc (term/car original))))))

(defn- delete-dropped
  "Delete each dropped value when the read has a frame and a slot.

  The kept list is :value either way."
  [state original kept target]
  (let [slot (nth-el target 1)
        instance (nth-el target 3)]
    (if (or (nil? target) (nil? slot) (nil? instance))
      (assoc state :value kept)
      (loop [pending (dropped-values original kept)
             kb (:kb state)
             query (:query state)]
        (if (nil? pending)
          (assoc state :kb kb :query query :value kept)
          (let [step (frame/delete-val kb instance slot (term/car pending)
                                       :query query)]
            (recur (term/cdr pending) (:kb step) (:query step))))))))

(defn filter-values
  "Apply a registered set-filter name to vals.

  :filter-known? is false when designator is not a registered symbol,
  including a Lisp list. :lambda-value is the list to keep. An error
  leaves :lambda-value as the original vals. pair-filter is not looked
  up here."
  [state vals designator km-int]
  (if-not (term/km-symbol? designator)
    (assoc state :filter-known? false)
    (let [key (term/symbol-name designator)
          registered (registry state)]
      (if-not (contains? registered key)
        (assoc state :filter-known? false)
        (let [f (get registered key)]
          (if-not (fn? f)
            (assoc (user-error state "Clojure function %s failed: not a function." key)
                   :filter-known? true
                   :lambda-value vals)
            (let [called (apply-host state f [vals] key (slot-self state) km-int)
                  returned (:lambda-value called)]
              (cond
                (:host-failed called)
                (assoc called :filter-known? true :lambda-value vals)
                (term/proper? returned)
                (assoc called :filter-known? true :lambda-value returned)
                :else
                (assoc (user-error called
                                   "Clojure function %s failed: set-filter should return a list."
                                   key)
                       :filter-known? true
                       :lambda-value vals)))))))))

(defn apply-filter
  "The value list after a general set-filter.

  An unrecognized designator records Unrecognized set-filter and keeps
  vals. An error from the function keeps vals. When remove? is false
  the function has still run and vals stay. When remove? is true and
  the read has a target, each dropped value is deleted and the kept
  list is the result."
  [state vals designator remove? target km-int]
  (let [before (count (:errors state))
        filtered (filter-values state vals designator km-int)]
    (clean
     (cond
       (not (:filter-known? filtered))
       (assoc (user-error filtered "Unrecognized set-filter %s!" (shown designator))
              :value vals)
       (> (count (:errors filtered)) before)
       (assoc filtered :value vals)
       remove?
       (delete-dropped filtered vals (:lambda-value filtered) target)
       :else
       (assoc filtered :value vals)))))
