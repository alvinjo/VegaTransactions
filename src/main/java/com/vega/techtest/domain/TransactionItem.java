package com.vega.techtest.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionItem {

    private String productName;
    private String productCode;
    private BigDecimal unitPrice;
    private Integer quantity;
    private String category;

}
