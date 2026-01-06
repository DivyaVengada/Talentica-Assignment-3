package com.company.payment.payment_backend.model.dto;

import lombok.Data;

@Data
public class AuthorizeRequest {
    private Double amount;
    private String paymentMethodNonce;
}
