package com.betbot.services;

import com.betbot.model.Bet;
import com.betbot.model.enums.Prediction;
import com.betbot.model.repository.BetRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BetSessionService {

    private final BetRepository betRepository;

    public BetSessionService(BetRepository betRepository) {
        this.betRepository = betRepository;
    }

    private Bet getOrCreateContestSession(Long id){
        Optional<Bet> contestSession = betRepository.findById(id);
        return contestSession.orElseGet(() -> {
            Bet newBet = new Bet();
            newBet.setPrediction(Prediction.WAIT);
            return betRepository.save(newBet);
        });
    };


    public List<Bet> getAll(Long chatId){
        return betRepository.getAllBetsByChatId(chatId);
    }

    public List<Bet> getActive(Long chatId){
        return betRepository.findAllByChatIdAndIsFinished(chatId, false);
    }




}
