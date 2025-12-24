import org.apache.flink.api.common.eventtime.WatermarkStrategy
import org.apache.flink.api.common.serialization.SimpleStringSchema
import org.apache.flink.connector.kafka.source.KafkaSource
import org.apache.flink.connector.kafka.source.enumerator.initializer.OffsetsInitializer
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment


object FlinkReadKafka {

  def main(args: Array[String]): Unit = {

    val env = StreamExecutionEnvironment.getExecutionEnvironment
    env.setParallelism(1)

    val kafkaSource = KafkaSource.builder[String]()
      .setBootstrapServers("localhost:9092")
      .setTopics("test-topic")
      .setGroupId("flink-local-group1")
      .setStartingOffsets(OffsetsInitializer.earliest())
      .setValueOnlyDeserializer(new SimpleStringSchema())
      .build()

    val stream = env
      .fromSource(
        kafkaSource,
        WatermarkStrategy.noWatermarks(),
        "KafkaSource"
      )

    stream
      .map(value => s"Received: $value")
      .print()
    //Received: {"c1":"v1"}
    //Received: {"c2":"v0"}
    //Received: {"c2":"v1"}
    //Received: {"c2":"v2"}
    //Received: {"c2":"v3"}
    //Received: {"c2":"v4"}

    env.execute("Flink Kafka Local Example")
  }
}
