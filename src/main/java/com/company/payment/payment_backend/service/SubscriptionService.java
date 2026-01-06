package com.company.payment.payment_backend.service;
import com.company.payment.payment_backend.model.Subscription;
import com.company.payment.payment_backend.model.dto.SubscriptionRequest;
import com.company.payment.payment_backend.model.dto.SubscriptionResponse;
import com.company.payment.payment_backend.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class SubscriptionService {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    public SubscriptionResponse createSubscription(SubscriptionRequest request) {
        String subscriptionId = UUID.randomUUID().toString();
        Subscription subscription = Subscription.builder()
                .subscriptionId(subscriptionId)
                .monthlyAmount(request.getMonthlyAmount())
                .status("ACTIVE")
                .createdAt(LocalDateTime.now())
                .build();
        subscriptionRepository.save(subscription);

        SubscriptionResponse response = new SubscriptionResponse();
        response.setSubscriptionId(subscriptionId);
        response.setStatus("ACTIVE");
        response.setMessage("Subscription created (mocked)");
        return response;
    }
}
