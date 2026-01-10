package com.vega.techtest.events;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vega.techtest.service.TransactionService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TransactionEventConsumer {

    private final TransactionService transactionService;
    private final ObjectMapper objectMapper;
    private final Counter transactionQueueSubmissionCounter;

    @Autowired
    public TransactionEventConsumer(TransactionService transactionService, ObjectMapper objectMapper, MeterRegistry meterRegistry) {
        this.transactionService = transactionService;
        this.objectMapper = objectMapper;

        this.transactionQueueSubmissionCounter = Counter.builder("transaction_submissions_via_queue")
                .description("Total number of transaction submissions via event queue")
                .register(meterRegistry);
    }

    @KafkaListener(topics = "transactions")
    public void processTransaction(String event) {
        try {
            TransactionEvent transactionEvent = objectMapper.readValue(event, TransactionEvent.class);

            log.debug("Processing transaction from queue with eventId {}, eventType {}, source {}",
                    transactionEvent.getEventId(), transactionEvent.getEventType(), transactionEvent.getSource());

            transactionService.processTransaction(transactionEvent.getData());
            transactionQueueSubmissionCounter.increment();
        } catch (JsonProcessingException e) {
            log.error("Failed to parse transaction event {}", event, e);
            //send to dlq
        }
    }

}
