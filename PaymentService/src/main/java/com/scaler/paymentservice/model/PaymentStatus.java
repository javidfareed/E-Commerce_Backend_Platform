package com.scaler.paymentservice.model;

public enum PaymentStatus {

    CREATED, PENDING, PAID, EXPIRED, CANCELLED, FAILED;

    //Important distinction:
    //- this represents the enum constant on which the method was called.
    //- next represents the argument passed to the method.
    public boolean canMoveTo(PaymentStatus next) {
        return switch (this) {
            case CREATED -> next == PENDING || next == FAILED;
            case PENDING -> next == PAID || next == EXPIRED || next == CANCELLED;
            default -> false; // PAID, EXPIRED, CANCELLED and FAILED are final
        };
    }
}
