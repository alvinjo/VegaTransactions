package com.vega.techtest.service;

import com.vega.techtest.domain.TransactionInput;
import com.vega.techtest.domain.TransactionItem;
import com.vega.techtest.entity.TransactionEntity;
import com.vega.techtest.repository.TransactionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
class TransactionServiceTest {

    @MockBean
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionService transactionService;

    @Test
    @DisplayName("Save transaction when input is valid")
    void processTransaction_validInput() {
        var input = buildTransactionInput();

        doReturn(new TransactionEntity()).when(transactionRepository).save(any());

        transactionService.processTransaction(input);

        verify(transactionRepository).save(any(TransactionEntity.class));
    }

    @Test
    @DisplayName("Throw exception when input is missing storeId")
    void processTransaction_missingStoreId() {
        var input = buildTransactionInput();
        input.setStoreId(null);

        assertThrows(IllegalArgumentException.class, () -> transactionService.processTransaction(input));
    }

    @Test
    @DisplayName("Throw exception when input is missing paymentMethod")
    void processTransaction_missingPaymentMethod() {
        var input = buildTransactionInput();
        input.setPaymentMethod(null);

        assertThrows(IllegalArgumentException.class, () -> transactionService.processTransaction(input));
    }

    private TransactionInput buildTransactionInput() {
        TransactionInput input = new TransactionInput();
        input.setCustomerId("CUST-001");
        input.setStoreId("STORE-001");
        input.setTillId("TILL-001");
        input.setPaymentMethod("cash");
        input.setTotalAmount(new java.math.BigDecimal("10"));
        input.setCurrency("GBP");
        input.setTimestamp(ZonedDateTime.of(2026, 1, 1, 1, 1, 1, 1, ZoneId.systemDefault()));

        // Add sample items
        input.setItems(List.of(
                new TransactionItem("Milk", "MILK001", new java.math.BigDecimal("2.50"), 1, "Dairy"),
                new TransactionItem("Bread", "BREAD001", new java.math.BigDecimal("1.50"), 1, "Bakery")
        ));

        return input;
    }

}