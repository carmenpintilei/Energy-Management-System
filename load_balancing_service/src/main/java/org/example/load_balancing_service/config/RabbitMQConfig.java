package org.example.load_balancing_service.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    
    // Input queue from data simulator
    public static final String INPUT_QUEUE = "load_balancer_queue";
    
    // Output queues to monitoring service replicas
    public static final String INGESTION_QUEUE_1 = "ingestion-queue-1";
    public static final String INGESTION_QUEUE_2 = "ingestion-queue-2";
    public static final String INGESTION_QUEUE_3 = "ingestion-queue-3";
    
    @Bean
    public Queue inputQueue() {
        return new Queue(INPUT_QUEUE, true);
    }
    
    @Bean
    public Queue ingestionQueue1() {
        return new Queue(INGESTION_QUEUE_1, true);
    }
    
    @Bean
    public Queue ingestionQueue2() {
        return new Queue(INGESTION_QUEUE_2, true);
    }
    
    @Bean
    public Queue ingestionQueue3() {
        return new Queue(INGESTION_QUEUE_3, true);
    }
    
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
