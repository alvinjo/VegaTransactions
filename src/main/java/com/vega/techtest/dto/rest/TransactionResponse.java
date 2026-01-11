package com.vega.techtest.dto.rest;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class TransactionResponse {

    private String transactionId;
    private String customerId;
    private String storeId;
    private String tillId;
    private String paymentMethod;
    private BigDecimal totalAmount;
    private String currency;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ")
    private ZonedDateTime transactionTimestamp;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ")
    private ZonedDateTime createdAt;

    private String status;
    private List<TransactionItemResponse> items;

    public TransactionResponse(String transactionId, String customerId, String storeId,
                               String tillId, String paymentMethod, BigDecimal totalAmount,
                               String currency, ZonedDateTime transactionTimestamp, String status) {
        this.transactionId = transactionId;
        this.customerId = customerId;
        this.storeId = storeId;
        this.tillId = tillId;
        this.paymentMethod = paymentMethod;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.transactionTimestamp = transactionTimestamp;
        this.status = status;
        this.createdAt = ZonedDateTime.now();
    }

}
