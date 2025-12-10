package com.ecom.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // ========== EXCHANGE ==========
    public static final String ORDER_EXCHANGE = "order.exchange";

    // ========== ROUTING KEYS ==========
    public static final String EMAIL_ROUTING_KEY = "order.email";
    public static final String ANALYTICS_ROUTING_KEY = "order.analytics";
    public static final String INVENTORY_ROUTING_KEY = "order.inventory";

    // ========== QUEUES ==========
    public static final String EMAIL_QUEUE = "order.email.queue";
    public static final String ANALYTICS_QUEUE = "order.analytics.queue";
    public static final String INVENTORY_QUEUE = "order.inventory.queue";
    public static final String INVENTORY_SUCCESS_QUEUE = "order.inventory.success.queue";
    public static final String INVENTORY_FAILED_QUEUE = "order.inventory.failed.queue";

    // ========== EXCHANGE BEAN ==========
    @Bean
    public TopicExchange orderExchange() {
        return new TopicExchange(ORDER_EXCHANGE);
    }

    // ========== QUEUE BEANS ==========
    @Bean
    public Queue emailQueue() {
        return new Queue(EMAIL_QUEUE, true); // durable = true
    }

    @Bean
    public Queue analyticsQueue() {
        return new Queue(ANALYTICS_QUEUE, true);
    }

    @Bean
    public Queue inventoryQueue() {
        return new Queue(INVENTORY_QUEUE, true);
    }

    @Bean
    public Queue inventorySuccessQueue() {
        return new Queue(INVENTORY_SUCCESS_QUEUE, true);
    }

    @Bean
    public Queue inventoryFailedQueue() {
        return new Queue(INVENTORY_FAILED_QUEUE, true);
    }

    // ========== BINDINGS ==========
    @Bean
    public Binding emailBinding(Queue emailQueue, TopicExchange orderExchange) {
        return BindingBuilder
                .bind(emailQueue)
                .to(orderExchange)
                .with(EMAIL_ROUTING_KEY);
    }

    @Bean
    public Binding analyticsBinding(Queue analyticsQueue, TopicExchange orderExchange) {
        return BindingBuilder
                .bind(analyticsQueue)
                .to(orderExchange)
                .with(ANALYTICS_ROUTING_KEY);
    }

    @Bean
    public Binding inventoryBinding(Queue inventoryQueue, TopicExchange orderExchange) {
        return BindingBuilder
                .bind(inventoryQueue)
                .to(orderExchange)
                .with(INVENTORY_ROUTING_KEY);
    }

    @Bean
    public Binding inventorySuccessBinding(Queue inventorySuccessQueue, TopicExchange orderExchange) {
        return BindingBuilder
                .bind(inventorySuccessQueue)
                .to(orderExchange)
                .with("order.inventory.success");
    }

    @Bean
    public Binding inventoryFailedBinding(Queue inventoryFailedQueue, TopicExchange orderExchange) {
        return BindingBuilder
                .bind(inventoryFailedQueue)
                .to(orderExchange)
                .with("order.inventory.failed");
    }

    // ========== JSON CONVERTER ==========
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}