package com.vega.techtest.adapter.mapper;

import com.vega.techtest.domain.TransactionItem;
import com.vega.techtest.dto.rest.TransactionItemRequest;
import com.vega.techtest.dto.rest.TransactionRequest;
import com.vega.techtest.domain.TransactionInput;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Map;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

//    public TransactionInput convert(TransactionRequest request) {
//        var transactionInput = new TransactionInput();
//        transactionInput.setCustomerId(request.getCustomerId());
//        transactionInput.setStoreId(request.getStoreId());
//        transactionInput.setTillId(request.getTillId());
//        transactionInput.setPaymentMethod(request.getPaymentMethod());
//        transactionInput.setTotalAmount(request.getTotalAmount());
//        transactionInput.setCurrency(request.getCurrency());
//        transactionInput.setTimestamp(request.getTimestamp());
//        transactionInput.setItems(new ArrayList<>());
//        for (TransactionItemRequest tir : request.getItems()) {
//            var transactionItem = new TransactionItem();
//            transactionItem.setProductName(tir.getProductName());
//            transactionItem.setProductCode(tir.getProductCode());
//            transactionItem.setUnitPrice(tir.getUnitPrice());
//            transactionItem.setQuantity(tir.getQuantity());
//            transactionItem.setCategory(tir.getCategory());
//            transactionInput.getItems().add(transactionItem);
//        }
//
//        return transactionInput;
//    }

    default TransactionInput convert(Map<String, Object> data) {
        return new TransactionInput();
    }

    TransactionInput convert(TransactionRequest request);

    TransactionItem convert(TransactionItemRequest request);

}
