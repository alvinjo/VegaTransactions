package com.vega.techtest.dto.rest;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionItemRequest {

    private String productName;
    private String productCode;
    private BigDecimal unitPrice;
    private Integer quantity;
    private String category;

//    public TransactionItemRequest(String productName, String productCode,
//                                  BigDecimal unitPrice, Integer quantity) {
//        this.productName = productName;
//        this.productCode = productCode;
//        this.unitPrice = unitPrice;
//        this.quantity = quantity;
//    }

} 