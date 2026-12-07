package com.eventhub.reservation_service.service;

import com.eventhub.reservation_service.Reservation;
import com.eventhub.reservation_service.client.EventClient;
import com.eventhub.reservation_service.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final EventClient eventClient;

    public ReservationService(
            ReservationRepository reservationRepository,
            EventClient eventClient) {
        this.reservationRepository = reservationRepository;
        this.eventClient = eventClient;
    }

    public Reservation createReservation(Reservation reservation) {

        eventClient.reserveSeats(
            reservation.getEventId(),
            reservation.getNumberOfSeats()
        );

        return reservationRepository.save(reservation);
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("Reservation not found with ID: " + id)
            );
    }

    public List<Reservation> getReservationsByParticipant(String participantId) {
        return reservationRepository.findByParticipantId(participantId);
    }

    public Reservation cancelReservation(Long id) {

        Reservation reservation = getReservationById(id);

        if (reservation.getStatus() ==
                com.eventhub.reservation_service.enums.ReservationStatus.CANCELLED) {
            return reservation;
        }

        eventClient.releaseSeats(
            reservation.getEventId(),
            reservation.getNumberOfSeats()
        );

        reservation.setStatus(
            com.eventhub.reservation_service.enums.ReservationStatus.CANCELLED
        );

        return reservationRepository.save(reservation);
    }
}