package com.eventledger.service;

import com.eventledger.model.Event;
import com.eventledger.repository.EventRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    public Event saveEvent(Event event) {
        return repository.findById(event.getEventId())
                .orElseGet(() -> repository.save(event));
    }

    public Event getEvent(String id) {
        return repository.findById(id).orElseThrow();
    }

    public List<Event> getEventsByAccount(String accountId) {
        return repository.findByAccountIdOrderByEventTimestampAsc(accountId);
    }

    public double getBalance(String accountId) {
        return getEventsByAccount(accountId).stream()
                .mapToDouble(e -> e.getType().equals("CREDIT") ? e.getAmount() : -e.getAmount())
                .sum();
    }
}
