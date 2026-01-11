package com.vega.techtest.adapter.controller;

import com.vega.techtest.adapter.mapper.TransactionMapper;
import com.vega.techtest.domain.TransactionInput;
import com.vega.techtest.domain.TransactionItem;
import com.vega.techtest.dto.rest.TransactionRequest;
import com.vega.techtest.dto.rest.TransactionResponse;
import com.vega.techtest.service.TransactionService;
import com.vega.techtest.utils.MetricHelper;
import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.vega.techtest.utils.Calculator.calculateAverageAmount;
import static com.vega.techtest.utils.MetricHelper.*;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private static final Logger logger = LoggerFactory.getLogger(TransactionController.class);

    private final TransactionService transactionService;
    private final TransactionMapper transactionMapper;
//    private final MeterRegistry meterRegistry;
    private final MetricHelper metricHelper;

    // Counters
    private final Counter transactionRestSubmissionCounter;
    private final Counter transactionRetrievalCounter;
    private final Counter transactionErrorCounter;

    // Timers
//    private final Timer transactionSubmissionTimer;
//    private final Timer transactionRetrievalTimer;

    // Distribution summaries
    private final DistributionSummary transactionAmountSummary;
    private final DistributionSummary transactionItemCountSummary;

    @Autowired
    public TransactionController(TransactionService transactionService, TransactionMapper transactionMapper,
                                 MeterRegistry meterRegistry, MetricHelper metricHelper) {
        this.transactionService = transactionService;
        this.transactionMapper = transactionMapper;
//        this.meterRegistry = meterRegistry;
        this.metricHelper = metricHelper;

        // Initialize counters
        this.transactionRestSubmissionCounter = metricHelper.buildCounter(MetricHelper.Metric.TRANSACTION_SUBMISSIONS_API);
        this.transactionRetrievalCounter = metricHelper.buildCounter(MetricHelper.Metric.TRANSACTION_RETRIEVALS);
        this.transactionErrorCounter = metricHelper.buildCounter(MetricHelper.Metric.TRANSACTION_ERRORS);

        // Initialize timers
//        this.transactionSubmissionTimer = metricHelper.buildTimer(MetricHelper.Metric.TRANSACTION_SUBMISSION_DURATION);
//        this.transactionRetrievalTimer = metricHelper.buildTimer(MetricHelper.Metric.TRANSACTION_RETRIEVAL_DURATION);

        // Initialize distribution summaries
        this.transactionAmountSummary = metricHelper.buildDistributionSummary(MetricHelper.Metric.TRANSACTION_AMOUNT);
        this.transactionItemCountSummary = metricHelper.buildDistributionSummary(MetricHelper.Metric.TRANSACTION_ITEM_COUNT);

    }

    /**
     * Legacy REST endpoint for supermarket tills to submit transactions
     * This simulates the existing system that tills currently use
     */
    @Timed(value = MetricHelper.CONST_TRANSACTION_SUBMISSION_DURATION, description = CONST_TRANSACTION_SUBMISSION_DURATION_DESCRIPTION)
    @PostMapping("/submit")
    public ResponseEntity<Map<String, Object>> submitTransaction(@RequestBody TransactionRequest request) {
//        Timer.Sample sample = Timer.start(meterRegistry);

        try {
            logger.info("Received transaction submission from till: {}", request.getTillId());

            TransactionInput transactionInput = transactionMapper.convert(request);
            TransactionResponse response = transactionService.processTransaction(transactionInput);

            // Record metrics
            transactionRestSubmissionCounter.increment();
//            sample.stop(transactionSubmissionTimer);

            // Record transaction amount and item count
            transactionAmountSummary.record(response.getTotalAmount().doubleValue());
            transactionItemCountSummary.record(response.getItems().size());

            // Record tagged metrics for store and till
            metricHelper.buildCounter(MetricHelper.Metric.TRANSACTION_SUBMISSIONS_BY_STORE, "store_id", request.getStoreId()).increment();
            metricHelper.buildCounter(MetricHelper.Metric.TRANSACTION_SUBMISSIONS_BY_TILL, "till_id", request.getTillId()).increment();
            metricHelper.buildCounter(MetricHelper.Metric.TRANSACTION_SUBMISSIONS_BY_PAYMENT_METHOD, "payment_method", request.getPaymentMethod()).increment();

            logger.info("Successfully processed transaction: {}", response.getTransactionId());

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Transaction processed successfully",
                    "transactionId", response.getTransactionId(),
                    "timestamp", response.getTransactionTimestamp()
            ));

        } catch (IllegalArgumentException e) {
            logger.warn("Invalid transaction request: {}", e.getMessage());
            transactionErrorCounter.increment();
//            sample.stop(transactionSubmissionTimer);

            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", "Invalid transaction data",
                    "error", e.getMessage()
            ));
        } catch (Exception e) {
            logger.error("Error processing transaction", e);
            transactionErrorCounter.increment();
//            sample.stop(transactionSubmissionTimer);

            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", "Failed to process transaction",
                    "error", "Internal server error"
            ));
        }
    }

    /**
     * Get transaction by ID
     */
    @Timed(value = CONST_TRANSACTION_RETRIEVAL_DURATION, description = CONST_TRANSACTION_RETRIEVAL_DURATION_DESCRIPTION)
    @GetMapping("/{transactionId}")
    public ResponseEntity<Object> getTransaction(@PathVariable String transactionId) {
//        Timer.Sample sample = Timer.start(meterRegistry);

        try {
            Optional<TransactionResponse> transaction = transactionService.getTransactionById(transactionId);
            transactionRetrievalCounter.increment();
//            sample.stop(transactionRetrievalTimer);

            if (transaction.isPresent()) {
                return ResponseEntity.ok(transaction.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Error retrieving transaction: {}", transactionId, e);
            transactionErrorCounter.increment();
//            sample.stop(transactionRetrievalTimer);

            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", "Failed to retrieve transaction",
                    "error", "Internal server error"
            ));
        }
    }

    /**
     * Get transactions by store
     */
    @Timed(value = CONST_TRANSACTION_RETRIEVAL_DURATION, description = CONST_TRANSACTION_RETRIEVAL_DURATION_DESCRIPTION)
    @GetMapping("/store/{storeId}")
    public ResponseEntity<Object> getTransactionsByStore(@PathVariable String storeId) {
//        Timer.Sample sample = Timer.start(meterRegistry);

        try {
            List<TransactionResponse> transactions = transactionService.getTransactionsByStoreId(storeId);
            transactionRetrievalCounter.increment();
//            sample.stop(transactionRetrievalTimer);

            return ResponseEntity.ok(Map.of(
                    "storeId", storeId,
                    "count", transactions.size(),
                    "transactions", transactions
            ));
        } catch (Exception e) {
            logger.error("Error retrieving transactions for store: {}", storeId, e);
            transactionErrorCounter.increment();
//            sample.stop(transactionRetrievalTimer);

            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", "Failed to retrieve transactions",
                    "error", "Internal server error"
            ));
        }
    }

    /**
     * Get transactions by customer
     */
    @Timed(value = CONST_TRANSACTION_RETRIEVAL_DURATION, description = CONST_TRANSACTION_RETRIEVAL_DURATION_DESCRIPTION)
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<Object> getTransactionsByCustomer(@PathVariable String customerId) {
//        Timer.Sample sample = Timer.start(meterRegistry);

        try {
            List<TransactionResponse> transactions = transactionService.getTransactionsByCustomer(customerId);
            transactionRetrievalCounter.increment();
//            sample.stop(transactionRetrievalTimer);

            return ResponseEntity.ok(Map.of(
                    "customerId", customerId,
                    "count", transactions.size(),
                    "transactions", transactions
            ));
        } catch (Exception e) {
            logger.error("Error retrieving transactions for customer: {}", customerId, e);
            transactionErrorCounter.increment();
//            sample.stop(transactionRetrievalTimer);

            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", "Failed to retrieve transactions",
                    "error", "Internal server error"
            ));
        }
    }

    /**
     * Get transactions by till
     */
    @Timed(value = CONST_TRANSACTION_RETRIEVAL_DURATION, description = CONST_TRANSACTION_RETRIEVAL_DURATION_DESCRIPTION)
    @GetMapping("/till/{tillId}")
    public ResponseEntity<Object> getTransactionsByTill(@PathVariable String tillId) {
//        Timer.Sample sample = Timer.start(meterRegistry);

        try {
            List<TransactionResponse> transactions = transactionService.getTransactionsByTill(tillId);
            transactionRetrievalCounter.increment();
//            sample.stop(transactionRetrievalTimer);

            return ResponseEntity.ok(Map.of(
                    "tillId", tillId,
                    "count", transactions.size(),
                    "transactions", transactions
            ));
        } catch (Exception e) {
            logger.error("Error retrieving transactions for till: {}", tillId, e);
            transactionErrorCounter.increment();
//            sample.stop(transactionRetrievalTimer);

            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", "Failed to retrieve transactions",
                    "error", "Internal server error"
            ));
        }
    }

    /**
     * Get transactions by date range
     */
    @Timed(value = CONST_TRANSACTION_RETRIEVAL_DURATION, description = CONST_TRANSACTION_RETRIEVAL_DURATION_DESCRIPTION)
    @GetMapping("/date-range")
    public ResponseEntity<Object> getTransactionsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) ZonedDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) ZonedDateTime endDate) {
//        Timer.Sample sample = Timer.start(meterRegistry);

        try {
            List<TransactionResponse> transactions = transactionService.getTransactionsByDateRange(startDate, endDate);
            transactionRetrievalCounter.increment();
//            sample.stop(transactionRetrievalTimer);

            return ResponseEntity.ok(Map.of(
                    "startDate", startDate,
                    "endDate", endDate,
                    "count", transactions.size(),
                    "transactions", transactions
            ));
        } catch (Exception e) {
            logger.error("Error retrieving transactions by date range", e);
            transactionErrorCounter.increment();
//            sample.stop(transactionRetrievalTimer);

            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", "Failed to retrieve transactions",
                    "error", "Internal server error"
            ));
        }
    }

    /**
     * Create sample transactions for testing (matches user report scenario)
     */
    @Timed(value = MetricHelper.CONST_TRANSACTION_SUBMISSION_DURATION, description = CONST_TRANSACTION_SUBMISSION_DURATION_DESCRIPTION)
    @PostMapping("/sample")
    public ResponseEntity<Map<String, Object>> createSampleTransaction() {
//        Timer.Sample sample = Timer.start(meterRegistry);

        try {
            // Create a sample supermarket transaction
            TransactionInput input = new TransactionInput();
            input.setCustomerId("CUST-" + (int) (Math.random() * 99999));
            input.setStoreId("STORE-001");
            input.setTillId("TILL-" + (int) (Math.random() * 10 + 1));
            input.setPaymentMethod(Math.random() > 0.5 ? "card" : "cash");
            input.setTotalAmount(new java.math.BigDecimal("7.69"));
            input.setCurrency("GBP");
            input.setTimestamp(ZonedDateTime.now());

            // Add sample items
            input.setItems(List.of(
                    new TransactionItem("Milk", "MILK001", new java.math.BigDecimal("2.50"), 1, "Dairy"),
                    new TransactionItem("Bread", "BREAD001", new java.math.BigDecimal("1.20"), 1, "Bakery"),
                    new TransactionItem("Coffee", "COFFEE001", new java.math.BigDecimal("3.99"), 1, "Beverages")
            ));

            TransactionResponse response = transactionService.processTransaction(input);
            transactionRestSubmissionCounter.increment();
//            sample.stop(transactionSubmissionTimer);

            // Record metrics for sample transaction
            transactionAmountSummary.record(response.getTotalAmount().doubleValue());
            transactionItemCountSummary.record(response.getItems().size());

            logger.info("Created sample transaction: {}", response.getTransactionId());

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Sample transaction created",
                    "transaction", response
            ));

        } catch (Exception e) {
            logger.error("Error creating sample transaction", e);
            transactionErrorCounter.increment();
//            sample.stop(transactionSubmissionTimer);

            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", "Failed to create sample transaction",
                    "error", e.getMessage()
            ));
        }
    }


    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "transaction-service",
                "timestamp", String.valueOf(System.currentTimeMillis())
        ));
    }

    /**
     * Get transaction statistics for a store
     */
    @Timed(value = CONST_TRANSACTION_RETRIEVAL_DURATION, description = CONST_TRANSACTION_RETRIEVAL_DURATION_DESCRIPTION)
    @GetMapping("/stats/{storeId}")
    public ResponseEntity<Map<String, Object>> getTransactionStats(@PathVariable String storeId) {
//        Timer.Sample sample = Timer.start(meterRegistry);

        try {
            logger.info("Calculating transaction statistics for store: {}", storeId);

            List<TransactionResponse> transactions = transactionService.getTransactionsByStoreId(storeId);

            if (transactions.isEmpty()) {
                logger.warn("No transactions found for store: {}", storeId);
                return ResponseEntity.ok(Map.of(
                        "storeId", storeId,
                        "message", "No transactions found for this store",
                        "totalTransactions", 0,
                        "totalAmount", 0.0,
                        "averageAmount", 0.0
                ));
            }

            // Calculate statistics
            int totalTransactions = transactions.size();
            BigDecimal totalAmount = transactions.stream()
                    .map(TransactionResponse::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal averageAmount = calculateAverageAmount(totalAmount, totalTransactions);

            logger.info("Store {} statistics - Total transactions: {}, Total amount: {}, Average amount: {}",
                    storeId, totalTransactions, totalAmount, averageAmount);

            transactionRetrievalCounter.increment();
//            sample.stop(transactionRetrievalTimer);

            return ResponseEntity.ok(Map.of(
                    "storeId", storeId,
                    "totalTransactions", totalTransactions,
                    "totalAmount", totalAmount.doubleValue(),
                    "averageAmount", averageAmount.doubleValue(),
                    "calculationNote", "Average calculated as total amount divided by transaction count"
            ));

        } catch (Exception e) {
            logger.error("Error calculating transaction statistics for store: {}", storeId, e);
            transactionErrorCounter.increment();
//            sample.stop(transactionRetrievalTimer);

            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "error",
                    "message", "Failed to calculate transaction statistics",
                    "error", "Internal server error"
            ));
        }
    }

} 