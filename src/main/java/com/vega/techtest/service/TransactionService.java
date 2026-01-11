package com.vega.techtest.service;

import com.vega.techtest.dto.rest.TransactionResponse;
import com.vega.techtest.dto.rest.TransactionItemResponse;
import com.vega.techtest.domain.TransactionInput;
import com.vega.techtest.entity.TransactionEntity;
import com.vega.techtest.entity.TransactionItemEntity;
import com.vega.techtest.repository.TransactionRepository;
import io.micrometer.common.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private static final Logger logger = LoggerFactory.getLogger(TransactionService.class);

    private final TransactionRepository transactionRepository;

    @Autowired
    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /**
     * Process and save a new transaction from the legacy REST API
     */
    @Transactional
    public TransactionResponse processTransaction(TransactionInput input) {
        logger.info("Processing transaction request for customerId: {}, storeId {}, tillId {}", input.getCustomerId(), input.getStoreId(), input.getTillId());

        // Generate transaction ID if not provided
        if (StringUtils.isEmpty(input.getTransactionId())){
            input.setTransactionId(generateTransactionId());
        }

        // Set timestamp if not provided
        if (input.getTimestamp() == null) {
            input.setTimestamp(ZonedDateTime.now());
        }

        // Validate request
        validateTransactionInput(input);

        // Create transaction entity
        TransactionEntity transaction = new TransactionEntity(
                input.getTransactionId(),
                input.getCustomerId(),
                input.getStoreId(),
                input.getTillId(),
                input.getPaymentMethod(),
                input.getTotalAmount()
        );

        transaction.setCurrency(input.getCurrency());
        transaction.setTransactionTimestamp(input.getTimestamp());

        // Create transaction items if provided
        if (input.getItems() != null && !input.getItems().isEmpty()) {
            List<TransactionItemEntity> items = input.getItems().stream()
                    .map(itemRequest -> new TransactionItemEntity(
                            transaction,
                            itemRequest.getProductName(),
                            itemRequest.getProductCode(),
                            itemRequest.getUnitPrice(),
                            itemRequest.getQuantity(),
                            itemRequest.getCategory()
                    ))
                    .collect(Collectors.toList());

            transaction.setItems(items);
        }

        // Save transaction
        TransactionEntity savedTransaction = transactionRepository.save(transaction);
        logger.info("Successfully saved transaction: {}", savedTransaction.getTransactionId());

        return convertToTransactionResponse(savedTransaction);
    }

    /**
     * Get transaction by ID
     */
    public Optional<TransactionResponse> getTransactionById(String transactionId) {
        return transactionRepository.findByTransactionId(transactionId)
                .map(this::convertToTransactionResponse);
    }

    /**
     * Get all transactions for a store
     */
    public List<TransactionResponse> getTransactionsByStoreId(String storeId) {
        return transactionRepository.findByStoreIdOrderByTransactionTimestampDesc(storeId)
                .stream()
                .map(this::convertToTransactionResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all transactions for a customer
     */
    public List<TransactionResponse> getTransactionsByCustomer(String customerId) {
        return transactionRepository.findByCustomerIdOrderByTransactionTimestampDesc(customerId)
                .stream()
                .map(this::convertToTransactionResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all transactions for a till
     */
    public List<TransactionResponse> getTransactionsByTill(String tillId) {
        return transactionRepository.findByTillIdOrderByTransactionTimestampDesc(tillId)
                .stream()
                .map(this::convertToTransactionResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get transactions within a date range
     */
    public List<TransactionResponse> getTransactionsByDateRange(ZonedDateTime startDate, ZonedDateTime endDate) {
        return transactionRepository.findTransactionsByDateRange(startDate, endDate)
                .stream()
                .map(this::convertToTransactionResponse)
                .collect(Collectors.toList());
    }

    /**
     * Generate a unique transaction ID
     */
    private String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Validate transaction request
     */
    private void validateTransactionInput(TransactionInput input) {
        if (input.getStoreId() == null || input.getStoreId().trim().isEmpty()) {
            throw new IllegalArgumentException("Store ID is required");
        }

        if (input.getPaymentMethod() == null || input.getPaymentMethod().trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method is required");
        }

        if (input.getTotalAmount() == null || input.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Total amount must be greater than zero");
        }

        // Validate items if provided
        if (input.getItems() != null) {
            BigDecimal calculatedTotal = input.getItems().stream()
                    .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (calculatedTotal.compareTo(input.getTotalAmount()) != 0) {
                logger.warn("Calculated total ({}) doesn't match provided total ({})",
                        calculatedTotal, input.getTotalAmount());
            }
        }
    }

    /**
     * Convert entity to response DTO
     */
    private TransactionResponse convertToTransactionResponse(TransactionEntity entity) {
        TransactionResponse response = new TransactionResponse(
                entity.getTransactionId(),
                entity.getCustomerId(),
                entity.getStoreId(),
                entity.getTillId(),
                entity.getPaymentMethod(),
                entity.getTotalAmount(),
                entity.getCurrency(),
                entity.getTransactionTimestamp(),
                entity.getStatus()
        );

        response.setCreatedAt(entity.getCreatedAt());

        // Convert items if present
        if (entity.getItems() != null && !entity.getItems().isEmpty()) {
            List<TransactionItemResponse> itemResponses = entity.getItems().stream()
                    .map(item -> new TransactionItemResponse(
                            item.getProductName(),
                            item.getProductCode(),
                            item.getUnitPrice(),
                            item.getQuantity(),
                            item.getCategory(),
                            item.getTotalPrice()
                            ))
                    .collect(Collectors.toList());

            response.setItems(itemResponses);
        }

        return response;
    }
} 