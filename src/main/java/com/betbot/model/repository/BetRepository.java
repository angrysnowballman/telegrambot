package com.betbot.model.repository;

import com.betbot.model.Bet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BetRepository extends JpaRepository<Bet, Long> {


    List<Bet> findAllByChatIdAndIsFinished(Long chatId, boolean isFinished);

    List<Bet> getAllBetsByChatId(Long chatId);// активные

}
