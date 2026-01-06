package com.company.payment.payment_backend.controller;
import com.company.payment.payment_backend.model.dto.WebhookEventRequest;
import com.company.payment.payment_backend.model.dto.WebhookEventResponse;
import com.company.payment.payment_backend.service.WebhookEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhook")
public class WebhookEventController {

    @Autowired
    private WebhookEventService webhookEventService;

    @PostMapping("/event")
    public WebhookEventResponse handleEvent(@RequestBody WebhookEventRequest request) {
        return webhookEventService.handleEvent(request);
    }
}
