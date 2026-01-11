package com.vega.techtest.dto.rest;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class TransactionRequest {

//    private String transactionId;
    private String customerId;
    private String storeId;
    private String tillId;
    private String paymentMethod;
    private BigDecimal totalAmount;
    private String currency = "GBP";

    private ZonedDateTime timestamp;

    private List<TransactionItemRequest> items;

}
