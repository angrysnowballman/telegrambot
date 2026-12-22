package com.betbot.model.repository;

import com.betbot.model.Bet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BetRepository extends JpaRepository<Bet, Long> {


    List<Bet> findAllByChatIdAndIsFinished(Long chatId, boolean isFinished);

    List<Bet> getAllBetsByChatId(Long chatId);// активные

    Optional<Bet> findByChatIdAndConfirmed(Long chatId, Boolean confirmed);


}
