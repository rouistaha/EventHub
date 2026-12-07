
package com.eventhub.event_service.controller;

import com.eventhub.event_service.Event;
import com.eventhub.event_service.service.EventService;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public List<Event> getAllEvents() {
        return eventService.getAllEvents();
    }

    @GetMapping("/{id}")
    public Event getEventById(@PathVariable Long id) {
        return eventService.getEventById(id);
    }

    @PostMapping
    public Event createEvent(@Valid @RequestBody Event event) {
        return eventService.createEvent(event);
    }


    @PutMapping("/{id}")
    public Event updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody Event event) {
        return eventService.updateEvent(id, event);
    }

    @DeleteMapping("/{id}")
    public void deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
    }


    @PostMapping("/{id}/reserve")
    public Event reserveSeats(
            @PathVariable Long id,
            @RequestParam Integer seats) {
        return eventService.reserveSeats(id, seats);
    }

    @PostMapping("/{id}/release")
    public Event releaseSeats(
            @PathVariable Long id,
            @RequestParam Integer seats) {
        return eventService.releaseSeats(id, seats);
    }
}
