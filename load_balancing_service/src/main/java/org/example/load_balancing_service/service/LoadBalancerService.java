package org.example.load_balancing_service.service;

import org.example.load_balancing_service.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class LoadBalancerService {
    
    private final RabbitTemplate rabbitTemplate;
    
    private final String[] queues = {
        RabbitMQConfig.INGESTION_QUEUE_1,
        RabbitMQConfig.INGESTION_QUEUE_2,
        RabbitMQConfig.INGESTION_QUEUE_3
    };
    
    public LoadBalancerService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }
    
    @RabbitListener(queues = RabbitMQConfig.INPUT_QUEUE)
    public void distributeData(Map<String, Object> sensorData) {
        String deviceId = (String) sensorData.get("sensorId");
        
        // Hash-based distribution: same device always goes to same replica
        int queueIndex = Math.abs(deviceId.hashCode() % 3);
        String targetQueue = queues[queueIndex];
        
        rabbitTemplate.convertAndSend(targetQueue, sensorData);
        
        System.out.println("[LOAD BALANCER] Routed " + deviceId + " → " + targetQueue + 
                " (index: " + queueIndex + ")");
    }
}
