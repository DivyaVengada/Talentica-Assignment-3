package com.company.payment.payment_backend.model.dto;

import lombok.Data;

@Data
public class WebhookEventRequest {
    private String eventId;
    private String eventType;
    private String payload;
}
