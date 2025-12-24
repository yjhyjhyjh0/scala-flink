ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "2.12.18"
val flinkVersion = "1.18.1"

lazy val root = (project in file("."))
  .settings(
    name := "scala-flink"
  )


//libraryDependencies ++= Seq(
////  "org.apache.flink" % "flink-streaming-scala" % "1.18.1",
////  "org.apache.flink" % "flink-clients"        % "1.18.1",
////  "org.apache.flink" %  "flink-connector-kafka" % "1.18.1"
//  // Core Flink API
//  "org.apache.flink" %% "flink-scala"              % "1.18.0",
//  "org.apache.flink" %% "flink-streaming-scala"     % "1.18.0",
//
//  // Flink clients
//  "org.apache.flink" %% "flink-clients"            % "1.18.0",
//
//  // Kafka connector
//  "org.apache.flink" % "flink-connector-kafka"      % "3.1.0-1.18"
//)

libraryDependencies ++= Seq(
  // Core Scala API
  "org.apache.flink" %% "flink-scala"            % flinkVersion,
  "org.apache.flink" %% "flink-streaming-scala"   % flinkVersion,

  // Flink clients (Java API artifact, OK for Scala apps)
  "org.apache.flink" %  "flink-clients"          % flinkVersion,

  // Connector base (REQUIRED for KafkaSource)
  "org.apache.flink" %  "flink-connector-base"    % flinkVersion,

  // Kafka connector compatible with Flink 1.18.x
  // Use one of the published 1.18-compatible versions
  "org.apache.flink" % "flink-connector-kafka"    % "3.0.2-1.18"
)