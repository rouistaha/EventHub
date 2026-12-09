
package com.eventhub.event_service.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class EventCancelledPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public EventCancelledPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(Long eventId, String title) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("eventId", eventId);
            payload.put("title", title);

            String message = objectMapper.writeValueAsString(payload);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EVENT_EXCHANGE,
                    "",
                    message
            );

            System.out.println("Published event.cancelled: " + message);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to publish event cancellation", e);
        }
    }
}
