
# scala-flink
Example of scala flink application

[Flink Official production check list](https://nightlies.apache.org/flink/flink-docs-stable/docs/ops/production_ready/#set-uuids-for-all-operators)

##
```
Q1-What Is the Meaning of the Kafka Connector Version (3.0.2-1.18)?
The version string for Flink connectors uses this pattern
<connector-major>.<connector-minor>.<connector-patch>-<flink-major>.<flink-minor>

Q2-java.lang.NoClassDefFoundError:
org/apache/flink/connector/base/source/reader/RecordEmitter
Starting from Flink 1.15+, all new Source API connectors (including KafkaSource) are built on top of connector-base.

Q3-Execute twice with same group id re-process same batch?
Flink does NOT rely on Kafka consumer group offsets
Kafka offsets are stored in Flink state, NOT in Kafka
group.id is used only for Kafka protocol / partition assignment
Offsets are checkpointed into Flink state
Kafka committed offsets are ignored by default
-> because this line
-> .setStartingOffsets(OffsetsInitializer.earliest())

Q4-How does Flink remember process state(offset)
-Checkpointing is enabled 
env.enableCheckpointing(10_000) // every 10 seconds
-A state backend is configured
import org.apache.flink.runtime.state.hashmap.HashMapStateBackend
env.setStateBackend(new HashMapStateBackend)
env.getCheckpointConfig.setCheckpointStorage("file:///tmp/flink-checkpoints")
-Checkpoints are restored on restart

Q5-What is usage of each checkpoint file? 
flink-checkpoints/957b5f7734dc815da2477ea3c56e561d/chk-7/_metadata  
flink-checkpoints/957b5f7734dc815da2477ea3c56e561d/shared 
flink-checkpoints/957b5f7734dc815da2477ea3c56e561d/taskowned

957b5f7734dc815da2477ea3c56e561d->job id
Metadata – how to restore (Job graph,operator IDs,kafka offsets)
Shared state – reusable across checkpoints (incremental checkpoints, To avoid rewriting unchanged state every checkpoint.)
Task-owned state – exclusive to one checkpoint (non incremental state,)

Q6-What does 13> means in print result
<subtask-id> >

Q7-What is usage of each file in savepoint? 
savepoint-3c1f4b-abc123/
├── _metadata
├── operator-<uid>-<hash>
│   └── state files
├── operator-<uid>-<hash>

Metadata – how to restore (Job graph,operator IDs,kafka offsets)
operator-<uid>-<hash>/ (Operator state)

Q8-How to enable RocksDB state backend?
import org.apache.flink.contrib.streaming.state.EmbeddedRocksDBStateBackend

env.setStateBackend(new EmbeddedRocksDBStateBackend(true))
env.getCheckpointConfig
  .setCheckpointStorage("s3://flink-checkpoints/prod")
 
Q9-How to enable HashMap state backend for testing
env.setStateBackend(new HashMapStateBackend)
env.getCheckpointConfig
  .setCheckpointStorage("s3://flink-checkpoints/dev")
  
Q10-How to mark uid on Operator more easily
implicit class WithUid[T](stream: DataStream[T]) {
  def uid(name: String): DataStream[T] =
    stream.uid(name)
}
source.uid("kafka-source")
  .map(parse).uid("parse")
  .filter(valid).uid("filter")


```