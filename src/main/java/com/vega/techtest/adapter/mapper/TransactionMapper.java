package com.vega.techtest.adapter.mapper;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.vega.techtest.domain.TransactionInput;
import com.vega.techtest.domain.TransactionItem;
import com.vega.techtest.dto.rest.TransactionItemRequest;
import com.vega.techtest.dto.rest.TransactionRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Map;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    default TransactionInput convert(Map<String, Object> data) {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return objectMapper.convertValue(data, TransactionInput.class);
    }

    @Mapping(target = "transactionId", ignore = true)
    TransactionInput convert(TransactionRequest request);

    TransactionItem convert(TransactionItemRequest request);

}
