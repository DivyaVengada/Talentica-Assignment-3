package com.company.payment.payment_backend.model.dto;

import lombok.Data;

@Data
public class SubscriptionResponse {
    private String subscriptionId;
    private String status;
    private String message;
}
