package com.vega.techtest.adapter.mapper;

import com.vega.techtest.domain.TransactionInput;
import com.vega.techtest.domain.TransactionItem;
import com.vega.techtest.dto.rest.TransactionItemRequest;
import com.vega.techtest.dto.rest.TransactionRequest;
import org.mapstruct.Mapper;

import java.util.Map;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    default TransactionInput convert(Map<String, Object> data) {
        return new TransactionInput();
    }

    TransactionInput convert(TransactionRequest request);

    TransactionItem convert(TransactionItemRequest request);

}
