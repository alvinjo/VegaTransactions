package com.vega.techtest.dto.messaging;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.Map;

/**
 * Kafka transaction event message format
 * This represents the event envelope that wraps transaction data
 * The data field is a generic Map to allow candidates to parse it themselves
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class KafkaTransactionEvent {

    @JsonProperty("eventId")
    private String eventId;

    @JsonProperty("eventType")
    private String eventType;

    @JsonProperty("eventTimestamp")
    private String eventTimestamp;

    @JsonProperty("source")
    private String source;

    @JsonProperty("version")
    private String version;

    @JsonProperty("data")
    private Map<String, Object> data;

}
