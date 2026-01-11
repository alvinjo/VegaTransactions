package com.vega.techtest.adapter.messaging.inbound;

public interface TransactionEventListener {

    void processTransaction(String event) throws Exception;

}
