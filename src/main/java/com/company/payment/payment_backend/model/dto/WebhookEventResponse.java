package com.company.payment.payment_backend.model.dto;

import lombok.Data;

@Data
public class WebhookEventResponse {
    private String eventId;
    private String status;
    private String message;
}
