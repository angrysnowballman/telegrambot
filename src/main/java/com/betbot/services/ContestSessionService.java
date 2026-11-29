package com.betbot.services;

import com.betbot.model.Contest;
import com.betbot.model.enums.ContentOfBet;
import com.betbot.model.enums.StatusBet;
import com.betbot.model.repository.ContestRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ContestSessionService {

    private final ContestRepository contestRepository;

    public ContestSessionService(ContestRepository contestRepository) {
        this.contestRepository = contestRepository;
    }

    private Contest getOrCreateContestSession(Long id){
        Optional<Contest> contestSession = contestRepository.findById(id);
        return contestSession.orElseGet(() -> {
            Contest newContest = new Contest();
            newContest.setResult(ContentOfBet.WAIT);
            return contestRepository.save(newContest);
        });
    };


    public List<Contest> getAll(Long chatId){
        return contestRepository.getAllBetsByChatId(chatId);
    }

    public List<Contest> getActive(Long chatId){
        return contestRepository.findAllByChatIdAndIsFinished(chatId, false);
    }




}
