package com.ecom.listener;

import com.ecom.model.Order;
import com.ecom.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderStatusListener {

    private final OrderRepository orderRepository;

    /**
     * Handles inventory success events
     * Updates order status from PENDING -> CONFIRMED
     */
    @RabbitListener(queues = "order.inventory.success.queue")
    @Transactional
    public void handleInventorySuccess(InventoryListener.InventoryEvent event) {
        log.info("📬 Received inventory SUCCESS for order: {}", event.getOrderId());

        Order order = orderRepository.findById(event.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() == Order.OrderStatus.PENDING) {
            order.setStatus(Order.OrderStatus.CONFIRMED);
            orderRepository.save(order);
            log.info("✅ Order {} status updated to CONFIRMED", order.getOrderNumber());
        }
    }

    /**
     * Handles inventory failure events
     * Updates order status from PENDING -> CANCELLED
     * TODO: Implement refund logic if payment was already processed
     */
    @RabbitListener(queues = "order.inventory.failed.queue")
    @Transactional
    public void handleInventoryFailure(InventoryListener.InventoryEvent event) {
        log.warn("⚠️ Received inventory FAILURE for order: {}", event.getOrderId());

        Order order = orderRepository.findById(event.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() == Order.OrderStatus.PENDING) {
            order.setStatus(Order.OrderStatus.CANCELLED);
            orderRepository.save(order);
            log.warn("❌ Order {} status updated to CANCELLED - Reason: {}",
                    order.getOrderNumber(), event.getMessage());

            // TODO: Trigger refund if payment was already processed
            // if ("COD".equals(order.getPaymentMethod())) {
            //     // No refund needed for COD
            // } else {
            //     paymentService.refund(order.getId());
            // }
        }
    }
}