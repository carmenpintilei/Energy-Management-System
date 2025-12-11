package org.example.auth_service.rabbitmq;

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
    public static final String AUTH_QUEUE = "sync_auth_queue";

    @Bean
    public FanoutExchange syncExchange() {
        return new FanoutExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue authQueue() {
        return new Queue(AUTH_QUEUE, false);
    }

    @Bean
    public Binding bindAuth(Queue authQueue, FanoutExchange exchange) {
        return BindingBuilder.bind(authQueue).to(exchange);
    }
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
