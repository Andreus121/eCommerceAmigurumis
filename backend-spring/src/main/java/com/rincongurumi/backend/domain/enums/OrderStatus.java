package com.rincongurumi.backend.domain.enums;

public enum OrderStatus {
    QUOTED,
    PENDING_INITIAL_PAYMENT,
    PAID,
    IN_CROCHET,
    READY_TO_SHIP,
    PENDING_FINAL_PAYMENT,
    SHIPPED,
    DELIVERED,
    CANCELLED
}
