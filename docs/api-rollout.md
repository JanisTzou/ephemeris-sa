# Planet and threshold enum rollout

Recompile callers and deploy them with the updated library. Calculation
rules and event times are unchanged.

## Update callers

| Previous usage | Migration |
| --- | --- |
| `Planet.EARTH` or `case EARTH` | Remove the Earth branch. Every value in `Planet.values()` is a valid observation target. |
| `PlanetCatalog.byName("Earth")` | Reject Earth as input. Lookup now throws `IllegalArgumentException`. |
| `RiseSetStatus.ALWAYS_ABOVE_HORIZON` | Use `RiseSetStatus.ALWAYS_ABOVE`. |
| `RiseSetStatus.ALWAYS_BELOW_HORIZON` | Use `RiseSetStatus.ALWAYS_BELOW`. |

Read each status with its key in `period.getStatuses()`. For example,
the Sun can stay below `HORIZON` and above `ASTRONOMICAL` in the same period.
See [event rules](agents/curated/astronomy-calculations-spec.md#events).

## Deploy and verify

1. Check stored values, messages and configuration. If callers persist
   planet ordinals, decode them with the old enum before upgrading. Mars
   through Neptune shifted down one index. Store names and flag Earth
   records for review.
2. For shared data, update readers to accept both status spellings before
   writers emit the new names. Map old names before calling `valueOf`.
3. Rebuild and test callers. Check all seven targets and the second period
   of `Sun-casey-2010-03-04` in the [reference cases](../src/test/resources/astronomy/days.tsv).
   Expect `ALWAYS_BELOW` for `HORIZON` and `ALWAYS_ABOVE` for `ASTRONOMICAL`.

## Roll back

Restore the previous caller and library together. Before restarting old
readers, restore compatible data or reverse the status name mapping and
any storage format changes.
