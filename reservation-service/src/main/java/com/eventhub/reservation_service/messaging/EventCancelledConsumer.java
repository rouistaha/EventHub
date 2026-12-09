
package com.eventhub.reservation_service.messaging;

import com.eventhub.reservation_service.Reservation;
import com.eventhub.reservation_service.service.ReservationService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class EventCancelledConsumer {

    private final ReservationService reservationService;
    private final ObjectMapper objectMapper;
    private final RabbitTemplate rabbitTemplate;

    public EventCancelledConsumer(
            ReservationService reservationService,
            ObjectMapper objectMapper,
            RabbitTemplate rabbitTemplate) {

        this.reservationService = reservationService;
        this.objectMapper = objectMapper;
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = "reservation.event.cancelled")
    public void handleEventCancelled(String message) {

        try {
            JsonNode payload = objectMapper.readTree(message);

            Long eventId = payload.get("eventId").asLong();

            System.out.println(
                    "Received event cancellation: " + eventId
            );

            List<Reservation> reservations =
                    reservationService.cancelReservationsForEvent(eventId);

            for (Reservation reservation : reservations) {

                Map<String, Object> notification = new HashMap<>();

                notification.put("eventId", reservation.getEventId());
                notification.put("reservationId", reservation.getId());
                notification.put("participantId", reservation.getParticipantId());
                notification.put("status", "CANCELLED");

                String notificationMessage =
                        objectMapper.writeValueAsString(notification);

                rabbitTemplate.convertAndSend(
                        "",
                        "reservation.cancelled",
                        notificationMessage
                );

                System.out.println(
                        "Published cancellation notification for participant: "
                        + reservation.getParticipantId()
                );
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to process event cancellation", e
            );
        }
    }
}
