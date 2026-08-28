package com.stockportfolio.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${app.alerts.rabbitmq.exchange:stock.alerts.exchange}")
    private String exchange;

    @Value("${app.alerts.rabbitmq.queue:stock.alerts.queue}")
    private String alertQueue;

    @Value("${app.alerts.rabbitmq.routing-key:stock.alerts.key}")
    private String alertRoutingKey;

    @Value("${app.alerts.rabbitmq.price-queue:stock.price.queue}")
    private String priceQueue;

    @Value("${app.alerts.rabbitmq.price-routing-key:stock.price.key}")
    private String priceRoutingKey;

    @Bean
    public TopicExchange stockTopicExchange() {
        return new TopicExchange(exchange);
    }

    @Bean
    public Queue alertQueue() {
        return QueueBuilder.durable(alertQueue).build();
    }

    @Bean
    public Queue priceQueue() {
        return QueueBuilder.durable(priceQueue).build();
    }

    @Bean
    public Binding alertBinding(Queue alertQueue, TopicExchange stockTopicExchange) {
        return BindingBuilder.bind(alertQueue).to(stockTopicExchange).with(alertRoutingKey);
    }

    @Bean
    public Binding priceBinding(Queue priceQueue, TopicExchange stockTopicExchange) {
        return BindingBuilder.bind(priceQueue).to(stockTopicExchange).with(priceRoutingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}
