# Other players

This package records other player characters, each lethal attack as a dated murder attempt, and the trust mark a caller copies from Bayesian inference. `som-other-name` is the name. `som-hostile-count` is how many of those attacks are recorded. Each attack is a `Som-Murder-Attempt` whose `som-attempt-at` is the date-time of the server page. `som-player-attempt` lists those attempts in occurrence order. The count is the length of that list. `som-trust-mark` is `trusted`, `uncertain`, or `untrustworthy`. Unset means inference has not answered. The probability table is not a slot.

`som-known-player` is the player's ordered index. Replace it with `now-has`. `som-known-player.km` avoids colliding with `Som-Other-Player.km` on Windows, and `som-player-attempt.km` avoids colliding with `Som-Murder-Attempt.km`. The folder is `social` so it does not collide with a component name. `Som-Social-Connection` remains on the personality package.

## What a view answers

Ask a new `Som-Social-View` after an index, a count, a mark, or a room flag changes. The answer remains on that view. The stance reads the count. It does not read the attempt frames.

`som-social-room` is the explored room that was entered. `som-entered-player` is the other player who entered it. Both are inputs and have no inverse.

`som-room-stance` is `stand` after one such death, `attack` after two, and `leave` after three or more, when the room is known unsafe (`som-safe-room` `f`), the player is on `som-known-player`, and the mark is `untrustworthy`. A known safe room (`t`) is `(:seq)`. `trusted` or `uncertain` in an unsafe room is `(:seq)`. A mark of `untrustworthy` with a count below 1 is empty. Unknown safety is empty. A missing fact is empty.

`som-social-gap` lists indexed players missing a name, a nonnegative count, or a mark, and a player whose mark is `untrustworthy` while the count is below 1. It then lists the asked room when that room is explored and `som-safe-room` is unset. `(:seq)` means both indexes are present and nothing is missing. A missing index is empty.

The rules do not emit `leave`, `attack`, or `stand`. Path rules do not read the mark. The level, route, and mobile chains do not read these conclusions.

## Bayesian evidence

The caller posts the attempts to `POST /bayes/inferences` on port 9081. The service does exact discrete inference and retains no model, session, or posterior. A case has an opaque id and an evidence map from a node id to one declared state. A value that is not a declared state is rejected as `Unknown node or state`. A node has at most eight states, so an open-ended date-time cannot be a state.

The posted network has two nodes. `incidents` has states `0`, `1`, `2`, and `3`. State `3` means three or more. Its unused prior is equal `0.25` on each state. `trust` is conditioned on `incidents`:

| incidents | trusted | uncertain | untrustworthy |
| --- | ---: | ---: | ---: |
| `0` | 0.70 | 0.25 | 0.05 |
| `1` | 0.15 | 0.25 | 0.60 |
| `2` | 0.10 | 0.15 | 0.75 |
| `3` | 0.05 | 0.05 | 0.90 |

Each murder attempt is one case, in occurrence order. The case id is that attempt's `som-attempt-at` date-time. The evidence is `incidents` set to that attempt's place in the list, capped at `3`. The service echoes the case id and does not read it when it computes the distribution. The date-time identifies the attempt in the request. It is not a probability input. The caller reads the marginal of the last case, the one conditioned on every attempt so far, and asserts only the unique most probable `trust` state as `som-trust-mark`. A tie asserts nothing.

No attempts is the single case whose id is `0` and whose evidence is `incidents` `0`. A live incident always posts at least the new attempt. A timeout, or HTTP 400, 413, 422, 503, or 500, still records the dated attempts and the count, and leaves the mark unset. More than 64 attempts exceeds the service's case limit and leaves the mark unset for the same reason. Probabilities are not stored in KM.
