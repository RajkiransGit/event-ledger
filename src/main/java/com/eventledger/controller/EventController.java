package com.eventledger.controller;

import com.eventledger.model.Event;
import com.eventledger.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @PostMapping("/events")
    public ResponseEntity<Event> createEvent(@Valid @RequestBody Event event) {
        Event saved = service.saveEvent(event);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/events/{id}")
    public Event getEvent(@PathVariable String id) {
        return service.getEvent(id);
    }

    @GetMapping("/events")
    public List<Event> getEvents(@RequestParam String account) {
        return service.getEventsByAccount(account);
    }

    @GetMapping("/accounts/{accountId}/balance")
    public double getBalance(@PathVariable String accountId) {
        return service.getBalance(accountId);
    }
}
