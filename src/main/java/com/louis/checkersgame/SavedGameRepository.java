package com.louis.checkersgame;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SavedGameRepository extends JpaRepository<SavedGame, Long> {

    // Find the most recent saved game for a user
    Optional<SavedGame> findFirstByUserOrderBySavedAtDesc(User user);

    // Delete all saved games for a user
    void deleteByUser(User user);
}