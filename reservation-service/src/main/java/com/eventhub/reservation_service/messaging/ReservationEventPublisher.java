package com.eventhub.reservation_service.messaging;

import com.eventhub.reservation_service.Reservation;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ReservationEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public ReservationEventPublisher(
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishReservationCreated(Reservation reservation) {
        try {
            Map<String, Object> message = Map.of(
                "reservationId", reservation.getId(),
                "eventId", reservation.getEventId(),
                "participantId", reservation.getParticipantId(),
                "numberOfSeats", reservation.getNumberOfSeats(),
                "status", reservation.getStatus().name()
            );

            String json = objectMapper.writeValueAsString(message);

            rabbitTemplate.convertAndSend(
                RabbitMQConfig.RESERVATION_QUEUE,
                json
            );

        } catch (JsonProcessingException e) {
            throw new RuntimeException(
                "Failed to serialize reservation event", e
            );
        }
    }
}