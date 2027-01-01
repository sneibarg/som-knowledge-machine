(ns som.km.lambda-test
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [clojure.test :refer [deftest is]]
            [som.km.engine :as engine]
            [som.km.frame :as frame]
            [som.km.lambda :as lambda]
            [som.km.read :as read]
            [som.km.term :as term]
            [som.km.unify :as unify]
            [som.km.utils :as utils]))

(defn- term-of [text]
  (:value (read/read-term text)))

(defn- evaluate
  [text & {:keys [kb query km-functions]}]
  (engine/evaluate text (cond-> {:kb kb :query query}
                          (some? km-functions) (assoc :km-functions km-functions))))

(defn- on
  [previous text & {:keys [km-functions]}]
  (evaluate text :kb (:kb previous) :query (:query previous) :km-functions km-functions))

(defn- mentions? [pattern state]
  (some #(re-find pattern %) (:errors state)))

(defn- own [result frame slot]
  (:value (frame/get-vals (:kb result) frame slot
                          :facet (symbol "own-properties"))))

(defn- stack-count [query]
  (count (utils/elements (:goal-stack query))))

(defn- slash [path]
  (str/replace path "\\" "/"))

(defn- temp-path [suffix]
  (.getAbsolutePath (java.io.File/createTempFile "km-lambda-" suffix)))

(defmacro with-temp
  [binding & body]
  `(let [~binding (temp-path ".km")]
     (try
       ~@body
       (finally
         (io/delete-file ~binding true)))))

(defn- age-of [who]
  (lambda/km-unique0
   (term/km-list (symbol "the") (symbol "age") (symbol "of") who)))

(deftest a-zero-argument-function-returns-one-symbol
  (let [read (evaluate "(function read-blue)"
                :km-functions {"read-blue" (fn [] (symbol "blue"))})]
    (is (:ok read))
    (is (nil? (:error read)))
    (is (empty? (:errors read)))
    (is (= (term-of "(blue)") (:value read)))))

(deftest a-nil-return-is-an-empty-value-list
  (let [read (evaluate "(function none)" :km-functions {"none" (fn [] nil)})]
    (is (nil? (:value read)))
    (is (empty? (:errors read)))))

(deftest a-star-return-names-the-procedure-and-the-raw-return
  (let [read (evaluate "(function returns-star)"
                :km-functions {"returns-star" (fn [] (symbol "*"))})]
    (is (nil? (:value read)))
    (is (mentions? #"returns-star" read))
    (is (mentions? #"fully evaluated" read))
    (is (mentions? #"\*" read))
    (is (not (mentions? #"function is not evaluated" read)))))

(deftest a-lisp-lambda-list-is-not-executed
  (let [read (evaluate "#'(LAMBDA () (LIST 'blue))")]
    (is (:ok read))
    (is (nil? (:error read)))
    (is (nil? (:value read)))
    (is (mentions? #"not a registered Clojure function" read))
    (is (mentions? #"LAMBDA" read))
    (is (not= (term-of "(blue)") (:value read)))))

(deftest self-is-the-frame-the-value-was-stored-on
  (let [stored (evaluate "(Box has (material (wood)) (item (#'read-material)))")
        read (on stored "(the item of Box)"
                 :km-functions
                 {"read-material"
                        (fn []
                          (lambda/km-unique0
                           (term/km-list (symbol "the") (symbol "material")
                                         (symbol "of") (symbol "Self"))))})]
    (is (empty? (:errors read)))
    (is (= (term-of "(wood)") (:value read)))))

(deftest km-unique0-returns-one-new-instance
  (let [declared (evaluate "(Widget has (superclasses (Thing)))")
        stored (on declared "(Holder has (item (#'make-widget)))")
        read (on stored "(the item of Holder)"
                 :km-functions
                 {"make-widget"
                        (fn []
                          (lambda/km-unique0
                           (term/km-list (symbol "a") (symbol "Widget"))))})
        made (term/car (:value read))
        classes (:value (frame/get-vals (:kb read) made (symbol "instance-of")))]
    (is (empty? (:errors read)))
    (is (term/singleton? (:value read)))
    (is (frame/anonymous-instance? (:kb read) made))
    (is (utils/member? (symbol "Widget") classes))))

(deftest a-quoted-aggregation-adds-one-to-the-max
  (let [declared (evaluate "(max-plus-one has (instance-of (Set-Aggregation-Slot))
                                            (aggregation-function ('#'max-plus-one)))")
        read (on declared "(the max-plus-one of (:set 1 2 3))"
                 :km-functions
                 {"max-plus-one"
                        (fn [vals]
                          (inc (apply max (utils/elements vals))))})]
    (is (empty? (:errors read)))
    (is (= (term-of "(4)") (:value read)))))

(deftest aggregation-errors-name-the-slot
  (let [missing (evaluate "(bare-agg has (instance-of (Set-Aggregation-Slot)))")
        missing-read (on missing "(the bare-agg of (:set 1 2))")
        unquoted (evaluate "(open-agg has (instance-of (Set-Aggregation-Slot))
                                           (aggregation-function (blue)))")
        unquoted-read (on unquoted "(the open-agg of (:set 1))")
        lisp (evaluate "(lisp-agg has (instance-of (Set-Aggregation-Slot))
                                      (aggregation-function ('#'(LAMBDA (VALS) blue))))")
        lisp-read (on lisp "(the lisp-agg of (:set 1))")]
    (is (mentions? #"No aggregation-function definition given for the Aggregation-Slot bare-agg" missing-read))
    (is (mentions? #"should be a" unquoted-read))
    (is (mentions? #"quoted function" unquoted-read))
    (is (mentions? #"open-agg" unquoted-read))
    (is (mentions? #"should be" lisp-read))
    (is (mentions? #"a function" lisp-read))
    (is (mentions? #"lisp-agg" lisp-read))
    (is (not= (term-of "(blue)") (:value lisp-read)))))

(deftest my-older-than-reads-ages-without-resetting-the-query
  (let [before (atom nil)
        after (atom nil)
        registry {"my-older-than"
                  (fn [fred joe]
                    (let [state (lambda/current-state)]
                      (reset! before
                              {:inferences (get-in state [:query :query-directed-inferences])
                               :depth (get-in state [:query :depth])
                               :stack (stack-count (:query state))
                               :situation (frame/current-situation (:kb state))
                               :registry (get-in state [:query :km-functions])}))
                    (let [older (age-of fred)
                          younger (age-of joe)
                          state (lambda/current-state)]
                      (reset! after
                              {:inferences (get-in state [:query :query-directed-inferences])
                               :depth (get-in state [:query :depth])
                               :stack (stack-count (:query state))
                               :situation (frame/current-situation (:kb state))
                               :registry (get-in state [:query :km-functions])})
                      (if (and (number? older) (number? younger) (> older younger))
                        (symbol "*Yes")
                        (symbol "*No"))))}
        fred (evaluate "(*Fred has (age (20)))")
        joe (on fred "(*Joe has (age (19)))")
        read (on joe "(*Fred my-older-than *Joe)" :km-functions registry)]
    (is (empty? (:errors read)))
    (is (= (term-of "(*Yes)") (:value read)))
    (is (pos? (:inferences @before)))
    (is (>= (:inferences @after) (:inferences @before)))
    (is (pos? (:depth @before)))
    (is (= (:depth @before) (:depth @after)))
    (is (pos? (:stack @before)))
    (is (= (:stack @before) (:stack @after)))
    (is (= (:situation @before) (:situation @after)))
    (is (identical? registry (:registry @before)))
    (is (identical? registry (:registry @after)))
    (is (nil? (get-in read [:kb :km-functions])))))

(deftest an-unregistered-path-is-a-syntax-error
  (let [read (evaluate "(*Fred my-older-than *Joe)")]
    (is (nil? (:value read)))
    (is (mentions? #"KM Syntax error" read))
    (is (not (mentions? #"No Clojure function" read)))))

(deftest a-registered-non-function-reports-the-missing-hash-quote
  (let [read (evaluate "(*Fred bad-op *Joe)" :km-functions {"bad-op" (symbol "nope")})]
    (is (nil? (:value read)))
    (is (mentions? #"not a Lisp function" read))
    (is (mentions? #"bad-op" read))
    (is (mentions? #"#'" read))))

(deftest an-arity-exception-stays-on-the-query
  (let [read (evaluate "(function needs-one)" :km-functions {"needs-one" (fn [x] x)})]
    (is (:ok read))
    (is (nil? (:value read)))
    (is (mentions? #"Clojure function needs-one failed:" read))))

(deftest omitting-the-registry-key-keeps-one-already-on-the-query
  (let [registry {"keep" (fn [] (symbol "yes"))}
        first (evaluate "(function keep)" :km-functions registry)
        kept (on first "(function keep)")
        cleared (on first "(function keep)" :km-functions {})]
    (is (= (term-of "(yes)") (:value first)))
    (is (= (term-of "(yes)") (:value kept)))
    (is (mentions? #"No Clojure function keep" cleared))))

(defn- unavailable? [label f]
  (let [thrown (try
                 (f (symbol "t"))
                 nil
                 (catch clojure.lang.ExceptionInfo caught
                   caught))]
    (and (instance? clojure.lang.ExceptionInfo thrown)
         (re-find (re-pattern (str label " is only available while a KM function is running"))
                  (.getMessage thrown)))))

(deftest callbacks-are-only-available-while-a-function-runs
  (is (unavailable? "km0" lambda/km0))
  (is (unavailable? "km-unique0" lambda/km-unique0))
  (is (unavailable? "km" lambda/km))
  (is (unavailable? "km-unique" lambda/km-unique))
  (is (nil? (lambda/current-state))))

(deftest set-filter-runs-and-keeps-the-original-values-when-the-flag-is-nil
  (let [calls (atom 0)
        stored (evaluate "(Fred has (color ((set-filter some-filter) red blue green)))")
        read (on stored "(the color of Fred)"
                 :km-functions
                 {"some-filter"
                        (fn [vals]
                          (swap! calls inc)
                          (term/km-list (term/car vals)))})
        kept (own read (symbol "Fred") (symbol "color"))]
    (is (empty? (:errors read)))
    (is (= 1 @calls))
    (is (= (term-of "(red blue green)") (:value read)))
    (is (utils/member? (symbol "blue") kept))
    (is (utils/member? (symbol "green") kept))))

(deftest set-filter-deletes-dropped-values-when-the-flag-is-set
  (let [stored (evaluate "(Fred has (color ((set-filter some-filter) red blue green)))")
        read (with-redefs [unify/remove-violating-instances? true]
               (on stored "(the color of Fred)"
                   :km-functions
                   {"some-filter"
                          (fn [vals]
                            (term/km-list (term/car vals)))}))
        kept (own read (symbol "Fred") (symbol "color"))]
    (is (empty? (:errors read)))
    (is (= (term-of "(red)") (:value read)))
    (is (utils/member? (symbol "red") kept))
    (is (not (utils/member? (symbol "blue") kept)))
    (is (not (utils/member? (symbol "green") kept)))))

(deftest an-unknown-set-filter-leaves-the-values
  (let [stored (evaluate "(Fred has (color ((set-filter no-such-filter) red blue)))")
        read (on stored "(the color of Fred)")]
    (is (= (term-of "(red blue)") (:value read)))
    (is (mentions? #"Unrecognized set-filter" read))))

(deftest a-file-that-stores-a-name-runs-the-function-when-queried
  (with-temp path
    (spit path "(Box has (item (#'read-blue)))\n" :encoding "UTF-8")
    (let [loaded (evaluate (str "(load-kb \"" (slash path) "\")"))
          read (on loaded "(the item of Box)"
                   :km-functions {"read-blue" (fn [] (symbol "blue"))})]
      (is (empty? (:errors loaded)))
      (is (empty? (:errors read)))
      (is (= (term-of "(blue)") (:value read))))))

(deftest a-file-that-stores-a-lisp-lambda-loads-and-does-not-run-it
  (with-temp path
    (spit path "(Box has (hue (#'(LAMBDA () (LIST 'blue)))))\n" :encoding "UTF-8")
    (let [loaded (evaluate (str "(load-kb \"" (slash path) "\")"))
          read (on loaded "(the hue of Box)")]
      (is (empty? (:errors loaded)))
      (is (nil? (:value read)))
      (is (mentions? #"not a registered Clojure function" read))
      (is (not= (term-of "(blue)") (:value read))))))

(deftest a-query-records-a-lisp-set-constraint
  (let [declared (evaluate "(every Gauge has (value ((set-constraint (#'(LAMBDA () (LIST 't))))
                                                                    (constraint ((#'(LAMBDA () (LIST 't))) and t)))))")
        stored (on declared "(_G1 has (instance-of (Gauge)) (value (1)))")
        read (on stored "(the value of _G1)")]
    (is (mentions? #"not a registered Clojure function" read))
    (is (mentions? #"set-constraint violation" read))
    (is (not= (term-of "(t)") (:value read)))))

(deftest a-load-ignores-a-lisp-constraint
  (with-temp path
    (spit path "(every Gauge has (value ((set-constraint (#'(LAMBDA () (LIST 't))))
                                                        (constraint ((#'(LAMBDA () (LIST 't))) and t)))))
(_G1 has (instance-of (Gauge)) (value (1)))
(the value of _G1)
" :encoding "UTF-8")
    (let [loaded (evaluate (str "(load-kb \"" (slash path) "\")"))]
      (is (empty? (:errors loaded)))
      (is (utils/member? 1 (own loaded (symbol "_G1") (symbol "value"))))
      (is (not (mentions? #"not a registered Clojure function" loaded)))
      (is (not (mentions? #"set-constraint violation" loaded)))
      (is (not (mentions? #"Constraint violation" loaded))))))

(deftest a-load-still-records-a-real-constraint-violation
  (with-temp path
    (spit path "(every Gauge has (value ((set-constraint (#'(LAMBDA () (LIST 't))))
                                                        (set-constraint (not t)))))
(_G1 has (instance-of (Gauge)) (value (1)))
(the value of _G1)
" :encoding "UTF-8")
    (let [loaded (evaluate (str "(load-kb \"" (slash path) "\")"))]
      (is (mentions? #"set-constraint violation" loaded))
      (is (not (mentions? #"not a registered Clojure function" loaded)))
      (is (utils/member? 1 (own loaded (symbol "_G1") (symbol "value")))))))
