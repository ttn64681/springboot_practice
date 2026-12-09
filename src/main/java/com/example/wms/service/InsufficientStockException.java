package com.example.wms.service;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String sku, String warehouse, int onHand, int requested) {
        super("Only " + onHand + " of " + sku + " in " + warehouse + ", requested " + requested);
    }
}
