
package com.eventhub.reservation_service.controller;

import com.eventhub.reservation_service.Reservation;
import com.eventhub.reservation_service.client.NotificationClient;
import com.eventhub.reservation_service.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final NotificationClient notificationClient;

    public ReservationController(
            ReservationService reservationService,
            NotificationClient notificationClient) {
        this.reservationService = reservationService;
        this.notificationClient = notificationClient;
    }

    @PostMapping
    public Reservation createReservation(
            @Valid @RequestBody Reservation reservation) {
        return reservationService.createReservation(reservation);
    }

    @GetMapping
    public List<Reservation> getAllReservations() {
        return reservationService.getAllReservations();
    }

    @GetMapping("/{id}")
    public Reservation getReservationById(@PathVariable Long id) {
        return reservationService.getReservationById(id);
    }

    @GetMapping("/participant/{participantId}")
    public List<Reservation> getReservationsByParticipant(
            @PathVariable String participantId) {
        return reservationService.getReservationsByParticipant(participantId);
    }

    @PutMapping("/{id}/cancel")
    public Reservation cancelReservation(@PathVariable Long id) {
        return reservationService.cancelReservation(id);
    }

    // Synchronous communication with Notification Service

    @GetMapping("/notifications")
    public List<Map<String, Object>> getAllNotifications() {
        return notificationClient.getAllNotifications();
    }

    @GetMapping("/notifications/participant/{participantId}")
    public List<Map<String, Object>> getParticipantNotifications(
            @PathVariable String participantId) {
        return notificationClient.getNotificationsByParticipant(participantId);
    }
}
