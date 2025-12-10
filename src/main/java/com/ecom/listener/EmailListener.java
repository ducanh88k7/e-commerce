package com.ecom.listener;

import com.ecom.config.RabbitMQConfig;
import com.ecom.model.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class EmailListener {

    private String buildEmailBody(OrderCreatedEvent orderCreatedEvent){
        StringBuilder sb = new StringBuilder();
        sb.append("Dear ").append(orderCreatedEvent.getUserName()).append(",\n\n");
        sb.append("Your Order #").append(orderCreatedEvent.getOrderId()).append(" has been confirmed! \n\n");
        sb.append("Order Details:\n");
        sb.append("====================\n");

        orderCreatedEvent.getItems().forEach(item->{
            sb.append("- ").append(item.getProductName())
                    .append(" x").append((item.getQuantity()))
                    .append((" - ")).append(item.getPrice()).append(" VND\n");
        });

        sb.append("====================\n");
        sb.append("Total : ").append(orderCreatedEvent.getTotalAmount()).append(" VND\n");
        sb.append("Shipping Address :").append(orderCreatedEvent.getShippingAddress()).append("\n\n");
        sb.append("Thank you for your purchase!");

        return sb.toString();

    }
    @RabbitListener(queues = RabbitMQConfig.EMAIL_QUEUE)
    public void handleOrderEmail(OrderCreatedEvent orderCreatedEvent){
        log.info("Processing email for Order #{}",orderCreatedEvent.getOrderId());

        try{
            Thread.sleep(2000);

            String emailBody = buildEmailBody(orderCreatedEvent);
            log.info("Email sent to {} - Order: {}",orderCreatedEvent.getUserEmail(),orderCreatedEvent.getOrderId());
            log.info("Email content: \n {}",emailBody);
        }catch (Exception e){
            log.error("Failed to send email for order {}: {}",orderCreatedEvent.getOrderId(),e.getMessage());
        }
    }
}
