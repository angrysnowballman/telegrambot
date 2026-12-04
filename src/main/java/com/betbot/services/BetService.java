package com.betbot.services;

import com.betbot.model.Event;
import com.betbot.model.enums.Status;
import com.betbot.model.enums.Category;
import com.betbot.model.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BetService {
    private final EventRepository eventRepository;
    private final UserSessionService userSessionService;

    public BetService(EventRepository eventRepository, UserSessionService userSessionService) {
        this.eventRepository = eventRepository;
        this.userSessionService = userSessionService;
    }

    @Transactional
    public Event create(Category category, double coefficient, LocalDateTime croneClose) {
        Event event = Event.builder()
                .category(category)
                .coefficient(coefficient)
                .croneClose(croneClose)
                .build();
        return this.eventRepository.save(event);
    }

    @Transactional
    public Event get(UUID id) {
        return eventRepository.getReferenceById(id);
    }

    @Transactional
    public void changeStatus(UUID id, Status status) {
        Event event = this.get(id);
        if (event == null || event.getStatus().equals(Status.PENDING)) return;

        event.setStatus(status);
        this.eventRepository.save(event);
    }

    public List<Event> getListByStatus(Status status) {
        List<Event> events = this.eventRepository.findAll();
        return events.stream().filter(event -> event.getStatus() == status).toList();
    }

//    public int getBalnce(Long chatId){
//        return userSessionService.getBalance(chatId);
//    }

//    public List<Bet> getActiveBets(Long chatId){
//        return betRepository.findAllByChatIdAndStatus(chatId, StatusBet.PENDING);
//    }
//
//    public List<Bet> getAllBets(Long chatId){
//        return betRepository.getAllBetsByChatId(chatId);
//    }
}
