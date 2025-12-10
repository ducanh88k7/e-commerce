package com.ecom.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class InventoryService {

    public void notifyLowStock(Long productId, Integer currentStock) {
        log.warn("Low stock alert for Product #{}: {} items remaining", productId, currentStock);
        // Send notification to admin
    }

    public void syncInventory() {
        log.info("Syncing inventory with warehouse system...");
    }
}
