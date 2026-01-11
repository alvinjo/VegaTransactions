package com.vega.techtest.adapter.messaging.inbound.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vega.techtest.adapter.mapper.TransactionMapper;
import com.vega.techtest.dto.messaging.KafkaTransactionEvent;
import com.vega.techtest.domain.TransactionInput;
import com.vega.techtest.adapter.messaging.inbound.TransactionEventListener;
import com.vega.techtest.service.TransactionService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class KafkaTransactionEventListener implements TransactionEventListener {

    private final TransactionService transactionService;
    private final ObjectMapper objectMapper;
    private final TransactionMapper transactionMapper;
    private final Counter transactionQueueSubmissionCounter;

    @Autowired
    public KafkaTransactionEventListener(TransactionService transactionService, ObjectMapper objectMapper, TransactionMapper transactionMapper, MeterRegistry meterRegistry) {
        this.transactionService = transactionService;
        this.objectMapper = objectMapper;
        this.transactionMapper = transactionMapper;

        this.transactionQueueSubmissionCounter = Counter.builder("transaction_submissions_via_queue")
                .description("Total number of transaction submissions via event queue")
                .register(meterRegistry);
    }

    @KafkaListener(topics = "transactions")
    public void processTransaction(String event) {
        try {
            KafkaTransactionEvent kafkaEvent = objectMapper.readValue(event, KafkaTransactionEvent.class);


            log.debug("Processing transaction from queue with eventId {}, eventType {}, source {}",
                    kafkaEvent.getEventId(), kafkaEvent.getEventType(), kafkaEvent.getSource());

//            TransactionInput transactionInput = objectMapper.convertValue(kafkaEvent.getData(), TransactionInput.class);

            TransactionInput transactionInput = transactionMapper.convert(kafkaEvent.getData());

            transactionService.processTransaction(transactionInput);
            transactionQueueSubmissionCounter.increment();
        } catch (JsonProcessingException e) {
            log.error("Failed to parse transaction event {}", event, e);
            //send to dlq
        }
    }

}
