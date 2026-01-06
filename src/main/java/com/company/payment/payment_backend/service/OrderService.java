package com.company.payment.payment_backend.service;

import com.company.payment.payment_backend.gateway.AuthorizeNetClient;
import com.company.payment.payment_backend.model.Order;
import com.company.payment.payment_backend.model.dto.*;
import com.company.payment.payment_backend.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import net.authorize.api.contract.v1.CreateTransactionResponse;
import net.authorize.api.contract.v1.MessageTypeEnum;
import net.authorize.api.contract.v1.TransactionResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final AuthorizeNetClient authorizeNetClient;

    // -------------------------------
    // PURCHASE (AUTH + CAPTURE)
    // -------------------------------
    public PurchaseResponse purchase(PurchaseRequest request) {

        CreateTransactionResponse apiResponse =
                authorizeNetClient.chargeUsingNonce(
                        BigDecimal.valueOf(request.getAmount()),
                        request.getPaymentMethodNonce()
                );

        String orderId = UUID.randomUUID().toString();
        PurchaseResponse response = new PurchaseResponse();

        if (isSuccess(apiResponse)) {
            TransactionResponse txn = apiResponse.getTransactionResponse();

            Order order = Order.builder()
                    .orderId(orderId)
                    .amount(request.getAmount())
                    .status("PURCHASED")
                    .createdAt(LocalDateTime.now())
                    .gateway("AUTHORIZE_NET")
                    .gatewayTransactionId(txn.getTransId())
                    .gatewayAuthCode(txn.getAuthCode())
                    .build();

            orderRepository.save(order);

            response.setOrderId(orderId);
            response.setStatus("PURCHASED");
            response.setMessage("Payment processed successfully");
        } else {
            response.setOrderId(orderId);
            response.setStatus("FAILED");
            response.setMessage(extractError(apiResponse));
        }

        return response;
    }

    // -------------------------------
    // AUTHORIZE ONLY
    // -------------------------------
    public AuthorizeResponse authorize(AuthorizeRequest request) {

        CreateTransactionResponse apiResponse =
                authorizeNetClient.authorizeUsingNonce(
                        BigDecimal.valueOf(request.getAmount()),
                        request.getPaymentMethodNonce()
                );

        String orderId = UUID.randomUUID().toString();
        AuthorizeResponse response = new AuthorizeResponse();

        if (isSuccess(apiResponse)) {
            TransactionResponse txn = apiResponse.getTransactionResponse();

            Order order = Order.builder()
                    .orderId(orderId)
                    .amount(request.getAmount())
                    .status("AUTHORIZED")
                    .createdAt(LocalDateTime.now())
                    .gateway("AUTHORIZE_NET")
                    .gatewayTransactionId(txn.getTransId())
                    .gatewayAuthCode(txn.getAuthCode())
                    .build();

            orderRepository.save(order);

            response.setOrderId(orderId);
            response.setStatus("AUTHORIZED");
            response.setMessage("Payment authorized");
        } else {
            response.setOrderId(orderId);
            response.setStatus("FAILED");
            response.setMessage(extractError(apiResponse));
        }

        return response;
    }

    // -------------------------------
    // CAPTURE
    // -------------------------------
    public CaptureResponse capture(CaptureRequest request) {

        Order order = orderRepository.findByOrderId(request.getOrderId());
        CaptureResponse response = new CaptureResponse();

        if (order == null || !"AUTHORIZED".equals(order.getStatus())) {
            response.setOrderId(request.getOrderId());
            response.setStatus("FAILED");
            response.setMessage("Order not found or not authorized");
            return response;
        }

        CreateTransactionResponse apiResponse =
                authorizeNetClient.capturePreviouslyAuthorized(
                        BigDecimal.valueOf(request.getAmount()),
                        order.getGatewayTransactionId()
                );

        if (isSuccess(apiResponse)) {
            order.setStatus("CAPTURED");
            orderRepository.save(order);

            response.setOrderId(order.getOrderId());
            response.setStatus("CAPTURED");
            response.setMessage("Payment captured");
        } else {
            response.setOrderId(order.getOrderId());
            response.setStatus("FAILED");
            response.setMessage(extractError(apiResponse));
        }

        return response;
    }

    // -------------------------------
    // CANCEL (LOCAL ONLY)
    // -------------------------------
    public CancelResponse cancel(CancelRequest request) {

        Order order = orderRepository.findByOrderId(request.getOrderId());
        CancelResponse response = new CancelResponse();

        if (order == null) {
            response.setOrderId(request.getOrderId());
            response.setStatus("FAILED");
            response.setMessage("Order not found");
            return response;
        }

        order.setStatus("CANCELLED");
        orderRepository.save(order);

        response.setOrderId(order.getOrderId());
        response.setStatus("CANCELLED");
        response.setMessage("Order cancelled");
        return response;
    }

    // -------------------------------
    // REFUND
    // -------------------------------
    public RefundResponse refund(RefundRequest request) {

        Order order = orderRepository.findByOrderId(request.getOrderId());
        RefundResponse response = new RefundResponse();

        if (order == null || (!"PURCHASED".equals(order.getStatus()) && !"CAPTURED".equals(order.getStatus()))) {
            response.setOrderId(request.getOrderId());
            response.setStatus("FAILED");
            response.setMessage("Order not refundable");
            return response;
        }

        CreateTransactionResponse apiResponse =
                authorizeNetClient.refundTransaction(
                        BigDecimal.valueOf(request.getAmount()),
                        order.getGatewayTransactionId()
                );

        if (isSuccess(apiResponse)) {
            order.setStatus("REFUNDED");
            orderRepository.save(order);

            response.setOrderId(order.getOrderId());
            response.setStatus("REFUNDED");
            response.setMessage("Payment refunded");
        } else {
            response.setOrderId(order.getOrderId());
            response.setStatus("FAILED");
            response.setMessage(extractError(apiResponse));
        }

        return response;
    }

    // -------------------------------
    // HELPERS
    // -------------------------------
    private boolean isSuccess(CreateTransactionResponse res) {
        return res != null
                && res.getMessages().getResultCode() == MessageTypeEnum.OK
                && res.getTransactionResponse() != null
                && "1".equals(res.getTransactionResponse().getResponseCode());
    }

    private String extractError(CreateTransactionResponse res) {
        if (res == null) return "Null response from gateway";

        if (res.getTransactionResponse() != null &&
                res.getTransactionResponse().getErrors() != null &&
                !res.getTransactionResponse().getErrors().getError().isEmpty()) {
            return res.getTransactionResponse().getErrors().getError().get(0).getErrorText();
        }

        if (res.getMessages() != null &&
                res.getMessages().getMessage() != null &&
                !res.getMessages().getMessage().isEmpty()) {
            return res.getMessages().getMessage().get(0).getText();
        }

        return "Unknown payment error";
    }
}