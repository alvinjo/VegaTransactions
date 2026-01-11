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
public class TransactionItemResponse {

    private String productName;
    private String productCode;
    private BigDecimal unitPrice;
    private Integer quantity;
    private String category;
    private BigDecimal totalPrice;

}
