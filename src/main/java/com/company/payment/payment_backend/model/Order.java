package com.company.payment.payment_backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderId;
    private Double amount;
    private String status;
    private LocalDateTime createdAt;
    // New fields
    private String gateway;                 // e.g., "AUTHORIZE_NET"
    private String gatewayTransactionId;    // Authorize.Net transId
    private String gatewayAuthCode;         // optional
}
