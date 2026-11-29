package com.betbot.model.repository;

import com.betbot.model.Contest;
import com.betbot.model.enums.StatusBet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContestRepository extends JpaRepository<Contest, Long> {


    List<Contest> findAllByChatIdAndIsFinished(Long chatId, boolean isFinished);

    List<Contest> getAllBetsByChatId(Long chatId);// активные

}
