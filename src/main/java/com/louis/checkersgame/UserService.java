
package com.louis.checkersgame;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SavedGameRepository savedGameRepository;

    // Create a new user and save to database
    public User createUser(String username, String password) {
        User user = new User(username, password);
        return userRepository.save(user);
    }

    // Find a user by their ID
    public User getUserById(Long id) {
        Optional<User> user = userRepository.findById(id);
        return user.orElse(null);
    }

    // Find a user by their username
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // Get all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Update user stats after a win
    public User recordWin(Long userId) {
        User user = getUserById(userId);
        if (user != null) {
            user.recordWin();
            return userRepository.save(user);
        }
        return null;
    }

    // Update user stats after a loss
    public User recordLoss(Long userId) {
        User user = getUserById(userId);
        if (user != null) {
            user.recordLoss();
            return userRepository.save(user);
        }
        return null;
    }

    // Delete a user
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    // ===== SAVE GAME METHODS =====

    /**
     * Save the current game state for a user
     */
    @Transactional
    public SavedGame saveGame(User user, Board board, Piece.PieceColor currentTurn,
                               boolean isMultiJumping, int selectedRow, int selectedCol,
                               boolean isAIGame) {
        // Delete any existing saved game for this user (only keep one save per user)
        savedGameRepository.deleteByUser(user);

        // Serialize the board state
        String boardState = GameStateSerializer.serializeBoard(board);

        // Create and save the new game state
        SavedGame savedGame = new SavedGame(
            user,
            boardState,
            currentTurn.toString(),
            isMultiJumping,
            selectedRow >= 0 ? selectedRow : null,
            selectedCol >= 0 ? selectedCol : null,
            isAIGame
        );

        return savedGameRepository.save(savedGame);
    }

    /**
     * Load the most recent saved game for a user
     */
    public Optional<SavedGame> loadGame(User user) {
        return savedGameRepository.findFirstByUserOrderBySavedAtDesc(user);
    }

    /**
     * Check if user has a saved game
     */
    public boolean hasSavedGame(User user) {
        return savedGameRepository.findFirstByUserOrderBySavedAtDesc(user).isPresent();
    }

    /**
     * Delete saved game for a user
     */
    @Transactional
    public void deleteSavedGame(User user) {
        savedGameRepository.deleteByUser(user);
    }
}