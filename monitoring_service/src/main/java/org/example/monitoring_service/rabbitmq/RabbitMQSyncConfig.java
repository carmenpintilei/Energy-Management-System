package org.example.monitoring_service.rabbitmq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQSyncConfig {

    public static final String SYNC_EXCHANGE_NAME = "sync_exchange";
    public static final String MONITORING_QUEUE = "sync_monitoring_queue";

    @Bean
    public Queue monitoringQueue() {
        return new Queue(MONITORING_QUEUE, true);
    }

    @Bean
    public FanoutExchange syncExchange() {
        return new FanoutExchange(SYNC_EXCHANGE_NAME);
    }

    @Bean
    public Binding bindMonitoring(Queue monitoringQueue, FanoutExchange exchange) {

        return BindingBuilder.bind(monitoringQueue).to(exchange);
    }
}