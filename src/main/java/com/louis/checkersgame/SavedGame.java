package com.louis.checkersgame;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity to store saved game state in the database
 */
@Entity
@Table(name = "saved_games")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SavedGame {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 10000)
    private String boardState;  // JSON representation of the board

    @Column(nullable = false)
    private String currentTurn;  // "RED" or "BLACK"

    @Column(nullable = false)
    private Boolean isMultiJumping = false;

    @Column
    private Integer selectedRow;

    @Column
    private Integer selectedCol;

    @Column(nullable = false)
    private Boolean isAIGame = false;

    @Column(nullable = false)
    private LocalDateTime savedAt;

    // Constructor for creating new saved game
    public SavedGame(User user, String boardState, String currentTurn,
                     Boolean isMultiJumping, Integer selectedRow, Integer selectedCol,
                     Boolean isAIGame) {
        this.user = user;
        this.boardState = boardState;
        this.currentTurn = currentTurn;
        this.isMultiJumping = isMultiJumping;
        this.selectedRow = selectedRow;
        this.selectedCol = selectedCol;
        this.isAIGame = isAIGame;
        this.savedAt = LocalDateTime.now();
    }
}