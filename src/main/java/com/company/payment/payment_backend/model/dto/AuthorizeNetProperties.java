package com.company.payment.payment_backend.model.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "authorizenet")
@Getter
@Setter
public class AuthorizeNetProperties {
    private String apiLoginId;
    private String transactionKey;
    private String environment; // "SANDBOX" or "PRODUCTION"
}
