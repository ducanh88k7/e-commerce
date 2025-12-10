package com.ecom.listener;

import com.ecom.config.RabbitMQConfig;
import com.ecom.model.OrderCreatedEvent;
import com.ecom.service.ProductService;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryListener {

    private final ProductService productService;
    private final RabbitTemplate rabbitTemplate;

    /**
     * Listens to INVENTORY queue and processes stock reduction
     * This runs ASYNCHRONOUSLY after order creation
     */
    @RabbitListener(queues = RabbitMQConfig.INVENTORY_QUEUE)
    @Transactional
    public void handleInventoryUpdate(OrderCreatedEvent event) {
        log.info("📦 Processing inventory for order: {}", event.getOrderId());

        try {
            // Reduce stock for each item
            for (OrderCreatedEvent.OrderItemInfo item : event.getItems()) {
                productService.decreaseStock(item.getProductId(), item.getQuantity());
                log.info("✅ Stock reduced for product {} - Quantity: {}",
                        item.getProductName(), item.getQuantity());
            }

            // Publish success event
            InventoryEvent successEvent = new InventoryEvent(
                    event.getOrderId(),
                    "SUCCESS",
                    "Stock reduced successfully"
            );

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.ORDER_EXCHANGE,
                    "order.inventory.success",
                    successEvent
            );

            log.info("✅ Inventory update completed for order: {}", event.getOrderId());

        } catch (Exception e) {
            log.error("❌ Inventory update failed for order: {}", event.getOrderId(), e);

            // Publish failure event
            InventoryEvent failureEvent = new InventoryEvent(
                    event.getOrderId(),
                    "FAILED",
                    "Failed to reduce stock: " + e.getMessage()
            );

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.ORDER_EXCHANGE,
                    "order.inventory.failed",
                    failureEvent
            );
        }
    }

    // Inner class for inventory status events


    @NoArgsConstructor
    public static class InventoryEvent {
        private Long orderId;
        private String status;
        private String message;

        public InventoryEvent(Long orderId, String status, String message) {
            this.orderId = orderId;
            this.status = status;
            this.message = message;
        }

        public Long getOrderId() { return orderId; }
        public String getStatus() { return status; }
        public String getMessage() { return message; }
    }
}