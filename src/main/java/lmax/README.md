# Mini LMAX architecture

A small version of the design described in [The LMAX Architecture](https://martinfowler.com/articles/lmax.html).

```
submit() --> [ ring buffer ] --> journal --> business logic
 1 thread     fixed, reused      1 thread     1 thread, in memory, no locks
```

| Idea | Where | Why |
|---|---|---|
| Ring buffer with sequence numbers | `RingBuffer` | No locks, no garbage per event, and back pressure when full |
| Batching | `EventProcessor` | A stage that falls behind catches up, with one disk sync per batch |
| Journal first | `Journal` | An event is on disk before it changes any state |
| Single-threaded business logic | `PositionService` | Simple, fast and deterministic |
| Recovery by replay | `Journal.replay` | The same inputs give the same state |

Run `LmaxDemo` to see the live state and the state rebuilt from the journal.

**Left out to keep it small:** replication to a second node, an output ring buffer, snapshots, cache-line padding
against false sharing, more than one producer, and repairing a journal cut off in the middle of a record. For real use, see the
[LMAX Disruptor](https://github.com/LMAX-Exchange/disruptor) library.
