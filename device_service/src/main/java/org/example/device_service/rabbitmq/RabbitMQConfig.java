package org.example.device_service.rabbitmq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;



@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "sync_exchange";
    public static final String DEVICE_QUEUE = "sync_device_queue";

    @Bean
    public FanoutExchange syncExchange() {
        return new FanoutExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue deviceQueue() {
        return new Queue(DEVICE_QUEUE, false);
    }

    @Bean
    public Binding bindDevice(Queue deviceQueue, FanoutExchange exchange) {
        return BindingBuilder.bind(deviceQueue).to(exchange);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
