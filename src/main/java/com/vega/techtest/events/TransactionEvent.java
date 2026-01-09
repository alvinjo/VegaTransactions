package com.vega.techtest.events;

import com.vega.techtest.dto.TransactionRequest;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransactionEvent {

    private String eventId;
    private String eventType;
    private String source;
    private String version;
    private TransactionRequest data;

}
