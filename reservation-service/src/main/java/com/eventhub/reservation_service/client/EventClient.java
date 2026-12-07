package com.eventhub.reservation_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
    name = "event-service",
    url = "${event-service.url}"
)
public interface EventClient {

    @PostMapping("/api/events/{id}/reserve")
    void reserveSeats(
        @PathVariable("id") Long id,
        @RequestParam("seats") Integer seats
    );

    @PostMapping("/api/events/{id}/release")
    void releaseSeats(
        @PathVariable("id") Long id,
        @RequestParam("seats") Integer seats
    );
}