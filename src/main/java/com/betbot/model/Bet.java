package com.betbot.model;

import com.betbot.model.enums.ContentOfBet;
import com.betbot.model.enums.StatusBet;
import com.betbot.model.enums.TypeOfBet;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "bets")
public class Bet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    private TypeOfBet type;

    @Enumerated(EnumType.STRING)
    private ContentOfBet result;

    @Column(nullable = false)
    private BigDecimal amount;

    private double coefficient;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime croneClose;

    private StatusBet status;

}