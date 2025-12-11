package org.example.monitoring_service.rabbitmq;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQDataConfig {

    public static final String DATA_QUEUE_NAME = "sensor.data.queue";


    @Bean
    public Queue sensorDataQueue() {
        return new Queue(DATA_QUEUE_NAME, true);
    }
}