
package com.eventhub.reservation_service.messaging;

import com.eventhub.reservation_service.service.ReservationService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class EventCancelledConsumer {

    private final ReservationService reservationService;
    private final ObjectMapper objectMapper;

    public EventCancelledConsumer(
            ReservationService reservationService,
            ObjectMapper objectMapper) {
        this.reservationService = reservationService;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "reservation.event.cancelled")
    public void handleEventCancelled(String message) {
        try {
            JsonNode payload = objectMapper.readTree(message);

            Long eventId = payload.get("eventId").asLong();

            System.out.println("Received event cancellation: " + eventId);

            reservationService.cancelReservationsForEvent(eventId);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to process event cancellation", e);
        }
    }
}
