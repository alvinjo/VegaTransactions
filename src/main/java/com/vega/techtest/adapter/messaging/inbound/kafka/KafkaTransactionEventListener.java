package com.vega.techtest.adapter.messaging.inbound.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vega.techtest.adapter.mapper.TransactionMapper;
import com.vega.techtest.adapter.messaging.inbound.TransactionEventListener;
import com.vega.techtest.domain.TransactionInput;
import com.vega.techtest.dto.messaging.KafkaTransactionEvent;
import com.vega.techtest.service.TransactionService;
import com.vega.techtest.utils.MetricHelper;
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
    private final MetricHelper metricHelper;

    @Autowired
    public KafkaTransactionEventListener(TransactionService transactionService, ObjectMapper objectMapper, TransactionMapper transactionMapper, MeterRegistry meterRegistry, MetricHelper metricHelper) {
        this.transactionService = transactionService;
        this.objectMapper = objectMapper;
        this.transactionMapper = transactionMapper;
        this.metricHelper = metricHelper;
    }

    @KafkaListener(topics = "transactions")
    public void processTransaction(String event) {
        try {
            KafkaTransactionEvent kafkaEvent = objectMapper.readValue(event, KafkaTransactionEvent.class);

            log.debug("Processing transaction from queue with eventId {}, eventType {}, source {}",
                    kafkaEvent.getEventId(), kafkaEvent.getEventType(), kafkaEvent.getSource());

            TransactionInput transactionInput = transactionMapper.convert(kafkaEvent.getData());

            transactionService.processTransaction(transactionInput);

            metricHelper.buildCounter(MetricHelper.Metric.TRANSACTION_SUBMISSIONS_VIA_QUEUE).increment();

        } catch (JsonProcessingException e) {
            log.error("Failed to parse transaction event {}", event, e);
            //send to dlq
        } catch (Exception ex) {
            log.error("Failed to process transaction event {}", event, ex);
        }
    }

}
