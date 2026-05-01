package com.ordersystem.controller;

import com.ordersystem.model.Order;
import com.ordersystem.model.PaymentStatus;
import com.ordersystem.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/initiate")
    public ResponseEntity<Map<String, Object>> initiatePayment(@RequestBody Map<String, Object> request) {
        Long orderId = Long.valueOf(request.get("orderId").toString());
        String paymentMethod = (String) request.get("paymentMethod");
        
        Map<String, Object> paymentInfo = paymentService.initiatePayment(orderId, paymentMethod);
        return new ResponseEntity<>(paymentInfo, HttpStatus.OK);
    }

    @PostMapping("/callback/{paymentMethod}")
    public ResponseEntity<Order> handlePaymentCallback(
            @PathVariable String paymentMethod,
            @RequestBody Map<String, Object> callbackData) {
        String paymentId = (String) callbackData.get("paymentId");
        String status = (String) callbackData.get("status");
        
        PaymentStatus paymentStatus = status.equals("SUCCESS") ? PaymentStatus.PAID : PaymentStatus.FAILED;
        Order updatedOrder = paymentService.handlePaymentCallback(paymentId, paymentStatus, callbackData);
        
        return new ResponseEntity<>(updatedOrder, HttpStatus.OK);
    }

    @PostMapping("/refund")
    public ResponseEntity<Order> processRefund(@RequestBody Map<String, Object> request) {
        Long orderId = Long.valueOf(request.get("orderId").toString());
        String refundReason = (String) request.get("refundReason");
        double refundAmount = Double.parseDouble(request.get("refundAmount").toString());
        
        Order updatedOrder = paymentService.processRefund(orderId, refundReason, refundAmount);
        return new ResponseEntity<>(updatedOrder, HttpStatus.OK);
    }

    @GetMapping("/status/{orderId}")
    public ResponseEntity<Map<String, Object>> getPaymentStatus(@PathVariable Long orderId) {
        PaymentStatus status = paymentService.getPaymentStatus(orderId);
        Map<String, Object> response = Map.of(
                "orderId", orderId,
                "paymentStatus", status.name()
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/verify-signature")
    public ResponseEntity<Map<String, Object>> verifyPaymentSignature(@RequestBody Map<String, Object> request) {
        Map<String, String> parameters = (Map<String, String>) request.get("parameters");
        String signature = (String) request.get("signature");
        
        boolean isValid = paymentService.verifyPaymentSignature(parameters, signature);
        Map<String, Object> response = Map.of(
                "isValid", isValid
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}