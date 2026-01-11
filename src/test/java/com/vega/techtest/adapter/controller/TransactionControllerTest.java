package com.vega.techtest.adapter.controller;

import com.vega.techtest.adapter.mapper.TransactionMapper;
import com.vega.techtest.dto.rest.TransactionItemRequest;
import com.vega.techtest.dto.rest.TransactionItemResponse;
import com.vega.techtest.dto.rest.TransactionRequest;
import com.vega.techtest.dto.rest.TransactionResponse;
import com.vega.techtest.service.TransactionService;
import com.vega.techtest.utils.MetricHelper;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @MockBean
    private TransactionService transactionService;

    @MockBean
    private TransactionMapper transactionMapper;

    @MockBean
    private MetricHelper metricHelper;

    @Mock
    private Counter counterMock;

    @Mock
    private DistributionSummary distributionSummaryMock;

    @Autowired
    private TransactionController transactionController;

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        objectMapper = new ObjectMapper();
//        objectMapper.registerModule(new JavaTimeModule());

        //Mock and ignore all the metrics since we're not testing it here
        transactionController.transactionRestSubmissionCounter = counterMock;
        transactionController.transactionAmountSummary = distributionSummaryMock;
        transactionController.transactionItemCountSummary = distributionSummaryMock;
        doReturn(counterMock).when(metricHelper).buildCounter(any(), any(), any());
        doNothing().when(counterMock).increment();
        doNothing().when(distributionSummaryMock).record(anyDouble());
    }

    @Test
    void submitTransaction() throws Exception {
        var request = buildTransactionRequest();
        request.setTimestamp(null);

        var stubbedResponse = buildTransactionResponse();

        doReturn(stubbedResponse).when(transactionService).processTransaction(any());

        mockMvc.perform(post("/api/transactions/submit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.transactionId").value(stubbedResponse.getTransactionId()))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.message").value("Transaction processed successfully"));

        verify(transactionService, times(1)).processTransaction(any());
    }

    private TransactionRequest buildTransactionRequest() {
        TransactionRequest request = new TransactionRequest();
        request.setCustomerId("CUST-001");
        request.setStoreId("STORE-001");
        request.setTillId("TILL-001");
        request.setPaymentMethod("cash");
        request.setTotalAmount(new java.math.BigDecimal("10"));
        request.setCurrency("GBP");
        request.setTimestamp(ZonedDateTime.of(2026, 1, 1, 1, 1, 1, 1, ZoneId.systemDefault()));

        // Add sample items
        request.setItems(List.of(
                new TransactionItemRequest("Milk", "MILK001", new java.math.BigDecimal("2.50"), 1, "Dairy"),
                new TransactionItemRequest("Bread", "BREAD001", new java.math.BigDecimal("1.50"), 1, "Bakery")
        ));

        return request;
    }

    private TransactionResponse buildTransactionResponse() {
        TransactionResponse response = new TransactionResponse();
        response.setTransactionId("TXN-AAA");
        response.setCustomerId("CUST-001");
        response.setStoreId("STORE-001");
        response.setTillId("TILL-001");
        response.setPaymentMethod("cash");
        response.setTotalAmount(new java.math.BigDecimal("10"));
        response.setCurrency("GBP");
        response.setTransactionTimestamp(ZonedDateTime.of(2026, 1, 1, 1, 1, 1, 1, ZoneId.systemDefault()));

        // Add sample items
        response.setItems(List.of(
                new TransactionItemResponse("Milk", "MILK001", new BigDecimal("2.50"), 1, "Dairy", new BigDecimal("2.50")),
                new TransactionItemResponse("Bread", "BREAD001", new BigDecimal("1.50"), 1, "Bakery", new BigDecimal("1.50"))
        ));

        return response;
    }

}