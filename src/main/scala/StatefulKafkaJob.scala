import org.apache.flink.streaming.api.scala._
import org.apache.flink.api.common.serialization.SimpleStringSchema
import org.apache.flink.connector.kafka.source.KafkaSource
import org.apache.flink.connector.kafka.source.enumerator.initializer.OffsetsInitializer
import org.apache.flink.api.common.eventtime.WatermarkStrategy
import org.apache.flink.runtime.state.hashmap.HashMapStateBackend

object StatefulKafkaJob {

  //flink run -s file:///tmp/flink-checkpoints/... flink-job.jar
  def main(args: Array[String]): Unit = {

    val env = StreamExecutionEnvironment.getExecutionEnvironment

    // 1️⃣ Enable checkpointing
    env.enableCheckpointing(10000)

    // 2️⃣ State backend
    env.setStateBackend(new HashMapStateBackend)
    env.getCheckpointConfig
      .setCheckpointStorage("file:///Users/huangdeon/Documents/code/code_v2/scala/scala-flink/scala-flink/flink-checkpoints")

    val source = KafkaSource.builder[String]()
      .setBootstrapServers("localhost:9092")
      .setTopics("test-topic")
      .setGroupId("flink-group")
      .setStartingOffsets(OffsetsInitializer.earliest())
      .setValueOnlyDeserializer(new SimpleStringSchema)
      .build()

    val stream = env
      .fromSource(source, WatermarkStrategy.noWatermarks(), "kafka-source")
      .uid("kafka-source") // stable UID

    stream
      .map(v => v)
      .uid("identity-map") // stable UID
      .print()
      .uid("stdout-sink")  // stable UID

//    env
//      .fromSource(source, WatermarkStrategy.noWatermarks(), "KafkaSource")
//      .print()

    env.execute("Stateful Kafka Job")
  }
}



