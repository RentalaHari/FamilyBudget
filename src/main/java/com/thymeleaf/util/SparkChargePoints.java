package com.thymeleaf.util;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;

import static org.apache.spark.sql.functions.*;

public class SparkChargePoints {

    public static void main(String[] args) {

        SparkSession spark = SparkSession.builder()
                .appName("ChargePoints 2017 Analysis")
                .master("local[*]")
                .getOrCreate();

        String inputPath = "electric-chargepoints-2017.csv";
        String outputPath = "chargepoints-2017-analysis";

        Dataset<Row> inputDF = spark.read()
                .option("header", "true")
                .option("inferSchema", "true")
                .csv(inputPath);

        Dataset<Row> resultDF = transform(inputDF);

        resultDF.show(false);

        resultDF.write()
                .mode("overwrite")
                .option("header", "true")
                .csv(outputPath);

        spark.stop();
    }

    /**
     * Transform method
     * Output columns:
     *  - chargepoint_id
     *  - avg_duration (hours)
     *  - max_duration (hours)
     */
    public static Dataset<Row> transform(Dataset<Row> df) {

        // Combine date and time into timestamps
        Dataset<Row> withTimestamps = df
                .withColumn(
                        "start_ts",
                        to_timestamp(
                                concat_ws(" ", col("startdate"), col("starttime")),
                                "yyyy-MM-dd HH:mm:ss"
                        )
                )
                .withColumn(
                        "end_ts",
                        to_timestamp(
                                concat_ws(" ", col("enddate"), col("endtime")),
                                "yyyy-MM-dd HH:mm:ss"
                        )
                );

        // Calculate duration in hours
        Dataset<Row> withDuration = withTimestamps
                .withColumn(
                        "duration_hours",
                        expr("(unix_timestamp(end_ts) - unix_timestamp(start_ts)) / 3600.0")
                )
                .filter(col("duration_hours").isNotNull())
                .filter(col("duration_hours").geq(0));

        // Aggregate per chargepoint
        return withDuration
                .groupBy(col("chargepoint_id"))
                .agg(
                        avg(col("duration_hours")).alias("avg_duration"),
                        max(col("duration_hours")).alias("max_duration")
                )
                .orderBy(col("chargepoint_id"));
    }
}
