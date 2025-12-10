package com.ecom.listener;

import com.ecom.config.RabbitMQConfig;
import com.ecom.model.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class AnalyticsListener {

    @RabbitListener(queues = RabbitMQConfig.ANALYTICS_QUEUE)
    public void handlerOrderAnalytics(OrderCreatedEvent orderCreatedEvent){
        try{
            Thread.sleep(1500);

            int totalItems = orderCreatedEvent.getItems().stream()
                    .mapToInt(OrderCreatedEvent.OrderItemInfo::getQuantity)
                    .sum();

            double avgItemPrice = orderCreatedEvent.getTotalAmount().doubleValue()/totalItems;

            log.info(" Analytics processed:");
            log.info("   - Order ID: {}", orderCreatedEvent.getOrderId());
            log.info("   - Total Items: {}", totalItems);
            log.info("   - Average Item Price: {}", String.format("%.2f", avgItemPrice));
            log.info("   - Customer: {}", orderCreatedEvent.getUserEmail());


        }catch (Exception e){
            log.error("Failed to process analytics for order {}: {}",orderCreatedEvent.getOrderId(),e.getMessage());
        }
    }
}
