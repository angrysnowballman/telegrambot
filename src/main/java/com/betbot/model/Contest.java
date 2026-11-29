package com.betbot.model;

import com.betbot.model.enums.ContentOfBet;
import com.betbot.model.enums.TypeOfBet;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Contest {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID idBet;

    private Long chatId;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createAt;

    private int amount;

    @Enumerated(EnumType.STRING)
    private ContentOfBet result;

    private boolean  isWin;

    private boolean isFinished;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeOfBet category;

    private String title;
}


