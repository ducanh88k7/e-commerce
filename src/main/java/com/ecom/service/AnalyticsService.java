package com.ecom.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
@Slf4j
public class AnalyticsService {

    public void trackOrderMetrics(Long orderId, BigDecimal amount, Integer itemCount) {
        log.info("Tracking metrics - Order: {}, Amount: {}, Items: {}", orderId, amount, itemCount);
        // Save to analytics DB, send to BigQuery, etc.
    }

    public void trackUserBehavior(Long userId, String action) {
        log.info("User {} performed action: {}", userId, action);
    }
}
