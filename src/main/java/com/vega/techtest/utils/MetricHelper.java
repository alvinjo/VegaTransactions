package com.vega.techtest.utils;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class MetricHelper {

    // Timer metric name and description constants for use with the @Timed annotation (string must be constant).
    public static final String CONST_TRANSACTION_SUBMISSION_DURATION = "transaction_submission_duration";
    public static final String CONST_TRANSACTION_SUBMISSION_DURATION_DESCRIPTION = "Time taken to process transaction submissions";
    public static final String CONST_TRANSACTION_RETRIEVAL_DURATION = "transaction_retrieval_duration";
    public static final String CONST_TRANSACTION_RETRIEVAL_DURATION_DESCRIPTION = "Time taken to retrieve transactions";

    private final MeterRegistry meterRegistry;

    @Autowired
    public MetricHelper(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @Getter
    public enum Metric {

        TRANSACTION_SUBMISSIONS_VIA_API(
                "transaction_submissions_via_api",
                "Total number of transaction submissions via REST API",
                null
        ),

        TRANSACTION_SUBMISSIONS_VIA_QUEUE(
                "transaction_submissions_via_queue",
                "Total number of transaction submissions via event queue",
                null
        ),

        TRANSACTION_RETRIEVALS(
                "transaction_retrievals",
                "Total number of transaction retrievals via REST API",
                null
        ),

        TRANSACTION_ERRORS(
                "transaction_errors",
                "Time taken to process transaction submissions",
                null
        ),


        TRANSACTION_SUBMISSION_DURATION(
                CONST_TRANSACTION_SUBMISSION_DURATION,
                CONST_TRANSACTION_SUBMISSION_DURATION_DESCRIPTION,
                null
        ),

        TRANSACTION_RETRIEVAL_DURATION(
                CONST_TRANSACTION_RETRIEVAL_DURATION,
                CONST_TRANSACTION_RETRIEVAL_DURATION_DESCRIPTION,
                null),

        TRANSACTION_AMOUNT(
                "transaction_amount",
                "Distribution of transaction amounts",
                "GBP"
        ),

        TRANSACTION_ITEM_COUNT(
                "transaction_item_count",
                "Distribution of number of items per transaction",
                "items"
        ),

        TRANSACTION_SUBMISSIONS_BY_STORE(
        "transaction_submissions_by_store",
                "Transaction submissions by store",
                null
        ),

        TRANSACTION_SUBMISSIONS_BY_TILL(
        "transaction_submissions_by_till",
                "Transaction submissions by till",
                null
        ),

        TRANSACTION_SUBMISSIONS_BY_PAYMENT_METHOD(
        "transaction_submissions_by_payment_method",
                "Transaction submissions by payment method",
                null
        );

        private final String name;
        private final String description;
        private final String baseUnit;

        Metric(String name, String description, String baseUnit) {
            this.name = name;
            this.description = description;
            this.baseUnit = baseUnit;
        }

    }


    public Counter buildCounter(Metric metric, String tagKey, String tagValue) {
        return Counter.builder(metric.name).description(metric.description).tag(tagKey, tagValue).baseUnit(metric.baseUnit)
                .register(meterRegistry);
    }

    public Counter buildCounter(Metric metric) {
        return Counter.builder(metric.name).description(metric.description).baseUnit(metric.baseUnit)
                .register(meterRegistry);
    }

    public Timer buildTimer(Metric metric, String tagKey, String tagValue) {
        return Timer.builder(metric.name).description(metric.description).tag(tagKey, tagValue).register(meterRegistry);
    }

    public Timer buildTimer(Metric metric) {
        return Timer.builder(metric.name).description(metric.description).register(meterRegistry);
    }

    public DistributionSummary buildDistributionSummary(Metric metric, String tagKey, String tagValue) {
        return DistributionSummary.builder(metric.name).description(metric.description).tag(tagKey, tagValue).baseUnit(metric.baseUnit)
                .register(meterRegistry);
    }

    public DistributionSummary buildDistributionSummary(Metric metric) {
        return DistributionSummary.builder(metric.name).description(metric.description).baseUnit(metric.baseUnit)
                .register(meterRegistry);
    }

}
