package com.betbot.services;

import com.betbot.model.Event;
import com.betbot.model.enums.Status;
import com.betbot.model.enums.Category;
import com.betbot.model.repository.EventRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class EventSessionService {

    private final EventRepository eventRepository;

    public EventSessionService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public Event create(Category category, double coefficient, LocalDateTime croneClose) {
        Event event = Event.builder()
                .category(category)
                .coefficient(coefficient)
                .croneClose(croneClose)
                .build();
        return this.eventRepository.save(event);
    }
    public Event getById(UUID id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Event not found: " + id));
    }

    public List<Event> getAll(){
        return  eventRepository.findAll();
    }

    public List<Event> getByCategory(Category category){
        return eventRepository.findAllByCategory(category);
    }

    public void changeStatus(UUID id, Status status) {
        Event event = this.getById(id);
        if (event == null || event.getStatus().equals(Status.PENDING)) return;

        event.setStatus(status);
        this.eventRepository.save(event);
    }

    public List<Event> getListByStatus(Status status) {
        List<Event> events = this.eventRepository.findAll();
        return events.stream().filter(event -> event.getStatus() == status).toList();
    }

}