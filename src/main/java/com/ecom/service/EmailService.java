package com.ecom.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    public void sendOrderConfirmation(String to, String orderNumber, String content) {
        log.info("Sending order confirmation email to: {}", to);
        // In production: integrate with SendGrid, AWS SES, etc.
    }

    public void sendShippingNotification(String to, String orderNumber, String trackingNumber) {
        log.info("Sending shipping notification to: {}", to);
    }
}