package com.louis.checkersgame;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private Integer wins = 0;

    @Column(nullable = false)
    private Integer losses = 0;

    @Column(nullable = false)
    private Integer gamesPlayed = 0;

    // Convenience constructor without id (for creating new users)
    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.wins = 0;
        this.losses = 0;
        this.gamesPlayed = 0;
    }

    // Increment wins
    public void recordWin() {
        this.wins++;
        this.gamesPlayed++;
    }

    // Increment losses
    public void recordLoss() {
        this.losses++;
        this.gamesPlayed++;
    }

    // Calculate win rate
    public double getWinRate() {
        if (gamesPlayed == 0) {
            return 0.0;
        }
        return (double) wins / gamesPlayed * 100;
    }
}