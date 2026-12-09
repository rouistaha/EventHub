
package com.eventhub.event_service.service;

import com.eventhub.event_service.Event;
import com.eventhub.event_service.repository.EventRepository;
import org.springframework.stereotype.Service;
import com.eventhub.event_service.ResourceNotFoundException;
import java.util.List;


import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.eventhub.event_service.messaging.EventCancelledPublisher;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final EventCancelledPublisher eventCancelledPublisher;

    public EventService(EventRepository eventRepository, EventCancelledPublisher eventCancelledPublisher) {
        this.eventRepository = eventRepository;
        this.eventCancelledPublisher = eventCancelledPublisher;
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() ->
            new ResourceNotFoundException("Event not found with ID: " + id)
        );
    }

    public Event createEvent(Event event) {
        event.setAvailableSeats(event.getTotalSeats());
        return eventRepository.save(event);
    }


    public Event updateEvent(Long id, Event updatedEvent) {
        Event existingEvent = getEventById(id);

        existingEvent.setTitle(updatedEvent.getTitle());
        existingEvent.setDescription(updatedEvent.getDescription());
        existingEvent.setLocation(updatedEvent.getLocation());
        existingEvent.setEventDate(updatedEvent.getEventDate());
        existingEvent.setTotalSeats(updatedEvent.getTotalSeats());
        existingEvent.setAvailableSeats(updatedEvent.getAvailableSeats());

        return eventRepository.save(existingEvent);
    }

    public void deleteEvent(Long id) {
        Event event = getEventById(id);

        eventCancelledPublisher.publish(
                event.getId(),
                event.getTitle()
        );

        eventRepository.delete(event);
    }


    @Transactional
    public Event reserveSeats(Long id, Integer seats) {
        Event event = getEventById(id);

        if (seats == null || seats < 1) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "At least one seat must be reserved"
            );
        }

        if (event.getAvailableSeats() < seats) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Not enough available seats"
            );
        }

        event.setAvailableSeats(event.getAvailableSeats() - seats);

        return eventRepository.save(event);
    }


    @Transactional
    public Event releaseSeats(Long id, Integer seats) {
        Event event = getEventById(id);

        if (seats == null || seats < 1) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "At least one seat must be released"
            );
        }

        if (event.getAvailableSeats() + seats > event.getTotalSeats()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cannot release more seats than were reserved"
            );
        }

        event.setAvailableSeats(event.getAvailableSeats() + seats);

        return eventRepository.save(event);
    }
}
