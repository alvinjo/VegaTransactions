package com.vega.techtest.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "transaction_items")
public class TransactionItemEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", referencedColumnName = "id")
    private TransactionEntity transaction;
    
    @Column(name = "product_name", nullable = false)
    private String productName;
    
    @Column(name = "product_code")
    private String productCode;
    
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;
    
    @Column(name = "quantity", nullable = false)
    private Integer quantity;
    
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;
    
    @Column(name = "category")
    private String category;

    public TransactionItemEntity(TransactionEntity transaction, String productName,
                               String productCode, BigDecimal unitPrice, Integer quantity, String category) {
        this.transaction = transaction;
        this.productName = productName;
        this.productCode = productCode;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.category = category;
        this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

}
