package com.betbot.services;

import com.betbot.model.Bet;
import com.betbot.model.Contest;
import com.betbot.model.enums.StatusBet;
import com.betbot.model.enums.TypeOfBet;
import com.betbot.model.repository.BetRepository;
import com.betbot.model.repository.ContestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BetService {
    private final BetRepository betRepository;
    private final UserSessionService userSessionService;

    public BetService(BetRepository betRepository, UserSessionService userSessionService) {
        this.betRepository = betRepository;
        this.userSessionService = userSessionService;
    }

    @Transactional
    public Bet create(TypeOfBet typeOfBet, double coefficient, LocalDateTime croneClose) {
        Bet bet = Bet.builder()
                .type(typeOfBet)
                .coefficient(coefficient)
                .croneClose(croneClose)
                .build();
        return this.betRepository.save(bet);
    }

    @Transactional
    public Bet get(UUID id) {
        return betRepository.getReferenceById(id);
    }

    @Transactional
    public void changeStatus(UUID id, StatusBet statusBet) {
        Bet bet = this.get(id);
        if (bet == null || bet.getStatus().equals(StatusBet.PENDING)) return;

        bet.setStatus(statusBet);
        this.betRepository.save(bet);
    }

    public List<Bet> getListByStatus(StatusBet status) {
        List<Bet> bets = this.betRepository.findAll();
        return bets.stream().filter(bet -> bet.getStatus() == status).toList();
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
