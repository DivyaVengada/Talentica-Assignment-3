package com.company.payment.payment_backend.model.dto;

import lombok.Data;

@Data
public class AuthorizeResponse {
    private String orderId;
    private String status;
    private String message;
}
