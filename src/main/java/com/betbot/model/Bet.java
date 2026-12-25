package com.betbot.model;

import com.betbot.model.enums.Prediction;
import com.betbot.model.enums.Category;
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
public class Bet {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID eventId;

    private Long chatId;

    private String title;

    private int amount;

    @Enumerated(EnumType.STRING)
    private Category category;

    @Enumerated(EnumType.STRING)
    private Prediction prediction;

    private boolean  isWin;

    private boolean isFinished;

    private Boolean confirmed;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createAt;

}


