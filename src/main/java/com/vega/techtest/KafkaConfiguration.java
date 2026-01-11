package com.vega.techtest;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;

@Configuration
public class KafkaConfiguration {

    /**
     * @param kafkaTemplate Springs kafka producer
     * @return The default error handler that will be used by all kafka listeners
     */
    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> kafkaTemplate) {
        //Use the kafka producer to send the failed record to the DLQ with the same partition
        DeadLetterPublishingRecoverer recover =
                new DeadLetterPublishingRecoverer(
                        kafkaTemplate, (record, ex) -> new TopicPartition(record.topic() + ".DLT", record.partition())
                );

        //Allow retries to be performed
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(recover, new ExponentialBackOffWithMaxRetries(3));

        //But do not waste retries on an invalid payload
        errorHandler.addNotRetryableExceptions(JsonProcessingException.class, IllegalArgumentException.class);
        return errorHandler;
    }

}
