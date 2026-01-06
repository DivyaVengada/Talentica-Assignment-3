package com.company.payment.payment_backend.service;

import com.company.payment.payment_backend.model.Subscription;
import com.company.payment.payment_backend.model.dto.SubscriptionRequest;
import com.company.payment.payment_backend.model.dto.SubscriptionResponse;
import com.company.payment.payment_backend.repository.SubscriptionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class SubscriptionServiceTest {

    private SubscriptionRepository subscriptionRepository;
    private SubscriptionService subscriptionService;

    @BeforeEach
    void setup() {
        subscriptionRepository = mock(SubscriptionRepository.class);
        subscriptionService = new SubscriptionService(subscriptionRepository);
    }

    @Test
    void testCreateSubscription() {
        SubscriptionRequest req = new SubscriptionRequest();
        req.setMonthlyAmount(29.99);

        SubscriptionResponse res = subscriptionService.createSubscription(req);

        assertEquals("ACTIVE", res.getStatus());
        verify(subscriptionRepository, times(1)).save(any(Subscription.class));
    }
}
