package com.company.payment.payment_backend.service;

import com.company.payment.payment_backend.model.WebhookEvent;
import com.company.payment.payment_backend.model.dto.WebhookEventRequest;
import com.company.payment.payment_backend.model.dto.WebhookEventResponse;
import com.company.payment.payment_backend.repository.WebhookEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class WebhookEventService {

    @Autowired
    private WebhookEventRepository webhookEventRepository;

    public WebhookEventResponse handleEvent(WebhookEventRequest request) {
        WebhookEvent existing = webhookEventRepository.findByEventId(request.getEventId());
        if (existing != null) {
            WebhookEventResponse response = new WebhookEventResponse();
            response.setEventId(request.getEventId());
            response.setStatus("IGNORED");
            response.setMessage("Duplicate event");
            return response;
        }
        WebhookEvent event = WebhookEvent.builder()
                .eventId(request.getEventId())
                .eventType(request.getEventType())
                .payload(request.getPayload())
                .receivedAt(LocalDateTime.now())
                .build();
        webhookEventRepository.save(event);

        WebhookEventResponse response = new WebhookEventResponse();
        response.setEventId(request.getEventId());
        response.setStatus("PROCESSED");
        response.setMessage("Event processed (mocked)");
        return response;
    }
}
