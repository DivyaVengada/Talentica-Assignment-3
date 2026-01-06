package com.company.payment.payment_backend.service;

import com.company.payment.payment_backend.model.WebhookEvent;
import com.company.payment.payment_backend.model.dto.WebhookEventRequest;
import com.company.payment.payment_backend.model.dto.WebhookEventResponse;
import com.company.payment.payment_backend.repository.WebhookEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class WebhookEventServiceTest {

    private WebhookEventRepository webhookEventRepository;
    private WebhookEventService webhookEventService;

    @BeforeEach
    void setup() {
        webhookEventRepository = mock(WebhookEventRepository.class);
        webhookEventService = new WebhookEventService(webhookEventRepository);
    }

    @Test
    void testHandleEvent_NewEvent() {
        WebhookEventRequest req = new WebhookEventRequest();
        req.setEventId("EVT123");
        req.setEventType("PAYMENT");
        req.setPayload("{}");

        when(webhookEventRepository.findByEventId("EVT123")).thenReturn(null);

        WebhookEventResponse res = webhookEventService.handleEvent(req);

        assertEquals("PROCESSED", res.getStatus());
        verify(webhookEventRepository).save(any(WebhookEvent.class));
    }

    @Test
    void testHandleEvent_Duplicate() {
        WebhookEvent existing = new WebhookEvent();
        existing.setEventId("EVT123");

        when(webhookEventRepository.findByEventId("EVT123")).thenReturn(existing);

        WebhookEventRequest req = new WebhookEventRequest();
        req.setEventId("EVT123");

        WebhookEventResponse res = webhookEventService.handleEvent(req);

        assertEquals("IGNORED", res.getStatus());
        verify(webhookEventRepository, never()).save(any());
    }
}
