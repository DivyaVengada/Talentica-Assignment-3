package com.company.payment.payment_backend.model.dto;

import lombok.Data;

@Data
public class RefundRequest {
    private String orderId;
    private Double amount;
}
