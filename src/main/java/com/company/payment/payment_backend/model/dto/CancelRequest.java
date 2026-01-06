package com.company.payment.payment_backend.model.dto;

import lombok.Data;

@Data
public class CancelRequest {
    private String orderId;
}
