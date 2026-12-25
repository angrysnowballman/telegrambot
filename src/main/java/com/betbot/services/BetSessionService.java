package com.betbot.services;

import com.betbot.model.Bet;
import com.betbot.model.enums.Category;
import com.betbot.model.enums.Prediction;
import com.betbot.model.repository.BetRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BetSessionService {

    private final BetRepository betRepository;

    public BetSessionService(BetRepository betRepository) {
        this.betRepository = betRepository;
    }

    private Bet getOrCreateBetSession(Long chatId){
        Optional<Bet> contestSession = betRepository.findByChatIdAndConfirmed(chatId, null);
        return contestSession.orElseGet(() -> {
            Bet newBet = new Bet();
            newBet.setChatId(chatId);
            return betRepository.save(newBet);
        });
    };


    public List<Bet> getAll(Long chatId){
        return betRepository.getAllBetsByChatId(chatId);
    }

    public List<Bet> getActive(Long chatId){
        return betRepository.findAllByChatIdAndIsFinished(chatId, false);
    }

    public Bet getByChatId(Long chatId){
        return getOrCreateBetSession(chatId);
    }

    public void setCategory(Long chatId, Category category) {
        Bet session = getOrCreateBetSession(chatId);
        session.setCategory(category);
        betRepository.save(session);
    }


    public Bet setPrediction(Long chatId, Prediction prediction) {
        Bet session = getOrCreateBetSession(chatId);
        session.setPrediction(prediction);
        return  betRepository.save(session);
    }

    public void setEventId(Long chatId, String eventId) {
        Bet session = getOrCreateBetSession(chatId);
        session.setEventId(UUID.fromString(eventId));
        betRepository.save(session);
    }


    public Bet setAmount(Long chatId, int amount) {
        Bet session = getOrCreateBetSession(chatId);
        session.setAmount(amount);
        return  betRepository.save(session);
    }

    public Bet setConfirmed(Long chatId) {
        Bet session = getOrCreateBetSession(chatId);
        session.setConfirmed(true);
        return  betRepository.save(session);
    }

    public Category getCategory(Long chatId) {
        return getOrCreateBetSession(chatId).getCategory();
    }


}
