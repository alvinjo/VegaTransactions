package com.vega.techtest.adapter.mapper;

import com.vega.techtest.domain.TransactionInput;
import com.vega.techtest.domain.TransactionItem;
import com.vega.techtest.dto.rest.TransactionItemRequest;
import com.vega.techtest.dto.rest.TransactionRequest;
import org.mapstruct.Mapper;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    default TransactionInput convert(Map<String, Object> data) {
        if (data == null) {
            return null;
        }

        TransactionInput input = new TransactionInput();

        input.setCustomerId((String) data.get("customerId"));
        input.setStoreId((String) data.get("storeId"));
        input.setTillId((String) data.get("tillId"));
        input.setPaymentMethod((String) data.get("paymentMethod"));
        input.setTotalAmount(data.get("totalAmount") == null ? null : new BigDecimal(data.get("totalAmount").toString()));
        input.setCurrency((String) data.getOrDefault("currency", "GBP"));

        // Parse timestamp if present, otherwise default to now
        Object timestampObj = data.get("timestamp");
        if (timestampObj != null) {
            input.setTimestamp(ZonedDateTime.parse(timestampObj.toString()));
        } else {
            input.setTimestamp(ZonedDateTime.now());
        }

        // Map nested items
        List<Map<String, Object>> items = (List<Map<String, Object>>) data.get("items");
        if (items != null) {
            input.setItems(items.stream()
                    .map(itemMap -> {
                        TransactionItem item = new TransactionItem();
                        item.setProductName((String) itemMap.get("productName"));
                        item.setProductCode((String) itemMap.get("productCode"));
                        item.setUnitPrice(itemMap.get("unitPrice") == null ? null : new BigDecimal(itemMap.get("unitPrice").toString()));
                        item.setQuantity(itemMap.get("quantity") == null ? 0 : ((Number) itemMap.get("quantity")).intValue());
                        item.setCategory((String) itemMap.get("category"));
                        return item;
                    })
                    .toList());
        } else {
            input.setItems(Collections.emptyList());
        }

        return input;
    }


    TransactionInput convert(TransactionRequest request);

    TransactionItem convert(TransactionItemRequest request);

}
