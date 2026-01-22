package org.example.monitoring_service.rabbitmq;

import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQDataConfig {

    @Value("${monitoring.queue:sensor.data.queue}")
    private String dataQueueName;

    public static final String DATA_QUEUE_NAME = "sensor.data.queue";


    @Bean
    public Queue sensorDataQueue() {
        return new Queue(dataQueueName, true);
    }

    @Bean
    public Queue overconsumptionQueue() {
        return new Queue("overconsumption_queue", true);
    }
}