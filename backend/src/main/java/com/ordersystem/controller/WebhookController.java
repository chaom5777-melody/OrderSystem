package com.ordersystem.controller;

import com.ordersystem.model.Order;
import com.ordersystem.model.PaymentStatus;
import com.ordersystem.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/webhook")
public class WebhookController {

    private static final Logger logger = LoggerFactory.getLogger(WebhookController.class);

    @Autowired
    private PaymentService paymentService;

    // 支付宝回调
    @PostMapping("/alipay/callback")
    public ResponseEntity<String> handleAlipayCallback(@RequestParam Map<String, String> params) {
        logger.info("Received Alipay callback: {}", params);
        
        try {
            // 验证签名
            String signature = params.get("sign");
            if (!paymentService.verifyPaymentSignature(params, signature)) {
                logger.warn("Invalid Alipay signature");
                return new ResponseEntity<>("fail", HttpStatus.BAD_REQUEST);
            }
            
            // 处理回调
            String paymentId = params.get("out_trade_no");
            String tradeStatus = params.get("trade_status");
            PaymentStatus paymentStatus = tradeStatus.equals("TRADE_SUCCESS") ? PaymentStatus.PAID : PaymentStatus.FAILED;
            
            paymentService.handlePaymentCallback(paymentId, paymentStatus, Map.of("params", params));
            
            return new ResponseEntity<>("success", HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error handling Alipay callback", e);
            return new ResponseEntity<>("fail", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 微信支付回调
    @PostMapping("/wechat/callback")
    public ResponseEntity<Map<String, String>> handleWechatCallback(@RequestBody Map<String, Object> requestBody) {
        logger.info("Received WeChat Pay callback: {}", requestBody);
        
        try {
            // 验证签名
            // 这里应该根据微信支付的签名验证规则进行验证
            
            // 处理回调
            Map<String, Object> result = (Map<String, Object>) requestBody.get("result");
            String paymentId = (String) result.get("out_trade_no");
            String tradeStatus = (String) result.get("trade_state");
            PaymentStatus paymentStatus = tradeStatus.equals("SUCCESS") ? PaymentStatus.PAID : PaymentStatus.FAILED;
            
            paymentService.handlePaymentCallback(paymentId, paymentStatus, requestBody);
            
            // 返回微信支付要求的格式
            Map<String, String> response = Map.of(
                    "return_code", "SUCCESS",
                    "return_msg", "OK"
            );
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error handling WeChat Pay callback", e);
            Map<String, String> response = Map.of(
                    "return_code", "FAIL",
                    "return_msg", "Internal error"
            );
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 信用卡支付回调
    @PostMapping("/creditcard/callback")
    public ResponseEntity<Map<String, Object>> handleCreditCardCallback(@RequestBody Map<String, Object> requestBody) {
        logger.info("Received Credit Card callback: {}", requestBody);
        
        try {
            // 验证签名
            // 这里应该根据信用卡支付平台的签名验证规则进行验证
            
            // 处理回调
            String paymentId = (String) requestBody.get("paymentId");
            String status = (String) requestBody.get("status");
            PaymentStatus paymentStatus = status.equals("APPROVED") ? PaymentStatus.PAID : PaymentStatus.FAILED;
            
            paymentService.handlePaymentCallback(paymentId, paymentStatus, requestBody);
            
            Map<String, Object> response = Map.of(
                    "status", "success",
                    "message", "Callback processed"
            );
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error handling Credit Card callback", e);
            Map<String, Object> response = Map.of(
                    "status", "error",
                    "message", "Internal error"
            );
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 银行转账回调
    @PostMapping("/bank/callback")
    public ResponseEntity<Map<String, Object>> handleBankTransferCallback(@RequestBody Map<String, Object> requestBody) {
        logger.info("Received Bank Transfer callback: {}", requestBody);
        
        try {
            // 验证签名
            // 这里应该根据银行的签名验证规则进行验证
            
            // 处理回调
            String paymentId = (String) requestBody.get("paymentId");
            String status = (String) requestBody.get("status");
            PaymentStatus paymentStatus = status.equals("COMPLETED") ? PaymentStatus.PAID : PaymentStatus.FAILED;
            
            paymentService.handlePaymentCallback(paymentId, paymentStatus, requestBody);
            
            Map<String, Object> response = Map.of(
                    "status", "success",
                    "message", "Callback processed"
            );
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error handling Bank Transfer callback", e);
            Map<String, Object> response = Map.of(
                    "status", "error",
                    "message", "Internal error"
            );
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 通用回调处理
    @PostMapping("/callback/{paymentMethod}")
    public ResponseEntity<Map<String, Object>> handleGenericCallback(@PathVariable String paymentMethod, @RequestBody Map<String, Object> requestBody) {
        logger.info("Received generic callback for {}: {}", paymentMethod, requestBody);
        
        try {
            // 验证签名
            // 这里应该根据支付平台的签名验证规则进行验证
            
            // 处理回调
            String paymentId = (String) requestBody.get("paymentId");
            String status = (String) requestBody.get("status");
            PaymentStatus paymentStatus = status.equals("SUCCESS") ? PaymentStatus.PAID : PaymentStatus.FAILED;
            
            paymentService.handlePaymentCallback(paymentId, paymentStatus, requestBody);
            
            Map<String, Object> response = Map.of(
                    "status", "success",
                    "message", "Callback processed"
            );
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error handling generic callback", e);
            Map<String, Object> response = Map.of(
                    "status", "error",
                    "message", "Internal error"
            );
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}