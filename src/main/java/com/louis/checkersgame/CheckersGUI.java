package com.louis.checkersgame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Optional;

/**
 * Enhanced CheckersGUI with improved visuals, valid move highlighting,
 * refactored code, and status bar
 */
public class CheckersGUI extends JFrame {

    // === CONSTANTS - Color Scheme ===
    private static final Color DARK_SQUARE = new Color(118, 150, 86);      // Forest green
    private static final Color LIGHT_SQUARE = new Color(238, 238, 210);    // Cream
    private static final Color SELECTED_HIGHLIGHT = new Color(255, 255, 102); // Bright yellow
    private static final Color VALID_MOVE_HINT = new Color(100, 255, 100);  // Bright green
    private static final Color VALID_JUMP_HINT = new Color(255, 50, 50);    // Bright red - MUCH more visible!
    private static final Color RED_PIECE = new Color(220, 20, 60);          // Crimson
    private static final Color BLACK_PIECE = new Color(40, 40, 40);         // Dark gray
    private static final Color KING_CROWN = new Color(255, 215, 0);         // Gold
    private static final Color STATUS_BAR_BG = new Color(60, 60, 60);       // Dark gray
    private static final Color STATUS_TEXT = Color.WHITE;

    private static final int TILE_SIZE = 80;
    private static final int BOARD_SIZE = 8;
    private static final int STATUS_BAR_HEIGHT = 40;

    // === GAME STATE ===
    private Piece.PieceColor currentTurn = Piece.PieceColor.RED;
    private boolean isMultiJumping = false;
    private ComputerPlayer computerPlayer = null;
    private boolean isAIGame = false;

    // === COMPONENTS ===
    private final Board board;
    private final GameRules gameRules;
    private JPanel gamePanel;
    private JLabel statusLabel;

    // === SELECTION STATE ===
    private Piece selectedPiece = null;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private ArrayList<int[]> validMoves = new ArrayList<>();

    // === USER TRACKING ===
    private User currentUser;
    private UserService userService;


    /**
     * Constructor - Initialize the GUI
     */
    public CheckersGUI(User user, UserService userService) {
        this.currentUser = user;
        this.userService = userService;

        board = new Board();
        gameRules = new GameRules(board);
        board.initializeBoard();

        initializeWindow();
        createComponents();
        layoutComponents();

        setVisible(true);

        // Prompt to load saved game after GUI is visible
        SwingUtilities.invokeLater(this::promptLoadSavedGame);
    }

    /**
     * Initialize the main window
     */
    private void initializeWindow() {
        setTitle("Checkers Game - " + currentUser.getUsername());
        setSize(TILE_SIZE * BOARD_SIZE, TILE_SIZE * BOARD_SIZE + STATUS_BAR_HEIGHT + 80);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    /**
     * Create all GUI components
     */
    private void createComponents() {
        // Game board panel
        gamePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                drawBoard(g2d);
            }
        };
        gamePanel.setPreferredSize(new Dimension(TILE_SIZE * BOARD_SIZE, TILE_SIZE * BOARD_SIZE));
        gamePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });

        // Status bar
        statusLabel = new JLabel();
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setBackground(STATUS_BAR_BG);
        statusLabel.setForeground(STATUS_TEXT);
        statusLabel.setOpaque(true);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setPreferredSize(new Dimension(TILE_SIZE * BOARD_SIZE, STATUS_BAR_HEIGHT));
        updateStatusBar();

        // Button panel
        JPanel buttonPanel = createButtonPanel();
    }

       /**
     * Create the button panel with all control buttons
     */
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        // Restart button
        JButton restartButton = new JButton("🔄 Restart Game");
        restartButton.setFont(new Font("Arial", Font.BOLD, 14));
        restartButton.addActionListener(e -> restartGame());
        buttonPanel.add(restartButton);

        // AI Toggle button
        JButton aiToggleButton = new JButton("🤖 Play vs AI");
        aiToggleButton.setFont(new Font("Arial", Font.BOLD, 14));
        aiToggleButton.addActionListener(e -> toggleAIMode(aiToggleButton));
        buttonPanel.add(aiToggleButton);

        // Save Game button
        JButton saveButton = new JButton("💾 Save Game");
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        saveButton.addActionListener(e -> saveGame());
        buttonPanel.add(saveButton);

        // Load Game button
        JButton loadButton = new JButton("📂 Load Game");
        loadButton.setFont(new Font("Arial", Font.BOLD, 14));
        loadButton.addActionListener(e -> loadGame());
        buttonPanel.add(loadButton);

        // Stats button
        JButton statsButton = new JButton("📊 My Stats");
        statsButton.setFont(new Font("Arial", Font.BOLD, 14));
        statsButton.addActionListener(e -> showStats());
        buttonPanel.add(statsButton);

        return buttonPanel;
    }
    // ============================================================
    // SAVE/LOAD GAME METHODS
    // ============================================================

    /**
     * Save the current game state
     */
    private void saveGame() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Save your current game?\nThis will overwrite any previous save.",
            "Save Game",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                userService.saveGame(
                    currentUser,
                    board,
                    currentTurn,
                    isMultiJumping,
                    selectedRow,
                    selectedCol,
                    isAIGame
                );

                JOptionPane.showMessageDialog(this,
                    "✅ Game saved successfully!\nYou can resume it next time you log in.",
                    "Game Saved",
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "❌ Error saving game: " + e.getMessage(),
                    "Save Failed",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Load a saved game
     */
    private void loadGame() {
        Optional<SavedGame> savedGameOpt = userService.loadGame(currentUser);

        if (savedGameOpt.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No saved game found!",
                "Load Game",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Load your saved game?\nCurrent game progress will be lost.",
            "Load Game",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                SavedGame savedGame = savedGameOpt.get();

                // Deserialize board
                GameStateSerializer.deserializeBoard(board, savedGame.getBoardState());

                // Restore game state
                currentTurn = Piece.PieceColor.valueOf(savedGame.getCurrentTurn());
                isMultiJumping = savedGame.getIsMultiJumping();
                selectedRow = savedGame.getSelectedRow() != null ? savedGame.getSelectedRow() : -1;
                selectedCol = savedGame.getSelectedCol() != null ? savedGame.getSelectedCol() : -1;
                isAIGame = savedGame.getIsAIGame();

                if (isAIGame && computerPlayer == null) {
                    computerPlayer = new ComputerPlayer(Piece.PieceColor.BLACK);
                }

                // Restore selected piece if in multi-jump
                if (isMultiJumping && selectedRow >= 0 && selectedCol >= 0) {
                    selectedPiece = board.getPieceAt(selectedRow, selectedCol);
                    calculateValidMoves();
                } else {
                    selectedPiece = null;
                    validMoves.clear();
                }

                repaint();
                updateStatusBar();

                JOptionPane.showMessageDialog(this,
                    "✅ Game loaded successfully!",
                    "Game Loaded",
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "❌ Error loading game: " + e.getMessage(),
                    "Load Failed",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Prompt user to load saved game (call this on startup)
     */
    public void promptLoadSavedGame() {
        if (userService.hasSavedGame(currentUser)) {
            int choice = JOptionPane.showConfirmDialog(this,
                "You have a saved game!\nWould you like to continue where you left off?",
                "Resume Game?",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

            if (choice == JOptionPane.YES_OPTION) {
                loadGame();
            } else {
                // Ask if they want to delete the save
                int deleteSave = JOptionPane.showConfirmDialog(this,
                    "Delete your saved game and start fresh?",
                    "Delete Save?",
                    JOptionPane.YES_NO_OPTION);

                if (deleteSave == JOptionPane.YES_OPTION) {
                    userService.deleteSavedGame(currentUser);
                }
            }
        }
    }
    /**
     * Layout all components in the frame
     */
    private void layoutComponents() {
        setLayout(new BorderLayout());
        add(statusLabel, BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);
    }

    /**
     * Update the status bar with current game information
     */
    private void updateStatusBar() {
        int redPieces = board.countPieces(Piece.PieceColor.RED);
        int blackPieces = board.countPieces(Piece.PieceColor.BLACK);

        String turnText = isMultiJumping ? currentTurn + " (JUMP AGAIN!)" : currentTurn + "'s Turn";
        String modeText = isAIGame ? " | 🤖 AI Mode" : " | 👥 2-Player";

        statusLabel.setText(String.format("   🔴 RED: %d   ⚫ BLACK: %d   |   %s%s   ",
            redPieces, blackPieces, turnText, modeText));
    }

    // ============================================================
    // DRAWING METHODS
    // ============================================================

    /**
     * Main drawing method - draws the entire board
     */
    private void drawBoard(Graphics2D g2d) {
        drawSquares(g2d);
        drawValidMoveHints(g2d);
        drawPieces(g2d);
    }

    /**
     * Draw the checkerboard squares
     */
    private void drawSquares(Graphics2D g2d) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                drawSingleSquare(g2d, row, col);
            }
        }
    }

    /**
     * Draw a single square on the board
     */
    private void drawSingleSquare(Graphics2D g2d, int row, int col) {
        boolean isDark = (row + col) % 2 == 1;
        boolean isSelected = (row == selectedRow && col == selectedCol);

        // Choose color
        Color squareColor;
        if (isSelected) {
            squareColor = SELECTED_HIGHLIGHT;
        } else {
            squareColor = isDark ? DARK_SQUARE : LIGHT_SQUARE;
        }

        g2d.setColor(squareColor);
        g2d.fillRect(col * TILE_SIZE, row * TILE_SIZE, TILE_SIZE, TILE_SIZE);

        // Draw border for selected square
        if (isSelected) {
            g2d.setColor(Color.ORANGE);
            g2d.setStroke(new BasicStroke(3));
            g2d.drawRect(col * TILE_SIZE + 2, row * TILE_SIZE + 2, TILE_SIZE - 4, TILE_SIZE - 4);
        }
    }

        /**
     * Draw hints for valid moves - ENHANCED for maximum visibility!
     */
    private void drawValidMoveHints(Graphics2D g2d) {
        if (selectedPiece == null || validMoves.isEmpty()) {
            return;
        }

        for (int[] move : validMoves) {
            int row = move[0];
            int col = move[1];

            // Determine if it's a jump or regular move
            boolean isJump = gameRules.isJumpMove(selectedRow, selectedCol, row, col);

            if (isJump) {
                // JUMP HINTS - Make them SUPER visible with pulsing effect!
                drawJumpHint(g2d, row, col);
            } else {
                // REGULAR MOVE HINTS - Simple green circle
                drawRegularMoveHint(g2d, row, col);
            }
        }
    }

    /**
     * Draw a highly visible jump hint (for required jumps)
     */
    private void drawJumpHint(Graphics2D g2d, int row, int col) {
        int x = col * TILE_SIZE;
        int y = row * TILE_SIZE;

        // Fill the entire square with semi-transparent red
        g2d.setColor(new Color(255, 50, 50, 100));
        g2d.fillRect(x, y, TILE_SIZE, TILE_SIZE);

        // Draw thick red border around the square
        g2d.setColor(new Color(255, 0, 0, 255));
        g2d.setStroke(new BasicStroke(5));
        g2d.drawRect(x + 3, y + 3, TILE_SIZE - 6, TILE_SIZE - 6);

        // Draw inner red border for double-line effect
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRect(x + 8, y + 8, TILE_SIZE - 16, TILE_SIZE - 16);

        // Draw large filled circle in center
        g2d.setColor(new Color(255, 100, 100, 200));
        g2d.fillOval(x + 15, y + 15, TILE_SIZE - 30, TILE_SIZE - 30);

        // Draw bright red border around circle
        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(4));
        g2d.drawOval(x + 15, y + 15, TILE_SIZE - 30, TILE_SIZE - 30);

        // Draw exclamation mark or arrow symbol to indicate MUST JUMP
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 36));
        FontMetrics fm = g2d.getFontMetrics();
        String symbol = "!";
        int textX = x + (TILE_SIZE - fm.stringWidth(symbol)) / 2;
        int textY = y + (TILE_SIZE + fm.getAscent()) / 2 - 5;

        // Draw shadow for text
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.drawString(symbol, textX + 2, textY + 2);

        // Draw white text
        g2d.setColor(Color.WHITE);
        g2d.drawString(symbol, textX, textY);
    }

    /**
     * Draw a regular move hint (for normal moves)
     */
    private void drawRegularMoveHint(Graphics2D g2d, int row, int col) {
        int x = col * TILE_SIZE;
        int y = row * TILE_SIZE;

        // Fill square with semi-transparent green
        g2d.setColor(new Color(100, 255, 100, 80));
        g2d.fillRect(x, y, TILE_SIZE, TILE_SIZE);

        // Draw green border
        g2d.setColor(new Color(0, 200, 0, 255));
        g2d.setStroke(new BasicStroke(4));
        g2d.drawRect(x + 5, y + 5, TILE_SIZE - 10, TILE_SIZE - 10);

        // Draw green circle
        g2d.setColor(new Color(100, 255, 100, 150));
        g2d.fillOval(x + 20, y + 20, TILE_SIZE - 40, TILE_SIZE - 40);

        // Draw border around circle
        g2d.setColor(new Color(0, 200, 0));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawOval(x + 20, y + 20, TILE_SIZE - 40, TILE_SIZE - 40);
    }

    /**
     * Draw all pieces on the board
     */
    private void drawPieces(Graphics2D g2d) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece != null) {
                    drawPiece(g2d, piece, row, col);
                }
            }
        }
    }

    /**
     * Draw a single piece
     */
    private void drawPiece(Graphics2D g2d, Piece piece, int row, int col) {
        int x = col * TILE_SIZE + 10;
        int y = row * TILE_SIZE + 10;
        int size = TILE_SIZE - 20;

        // Draw piece shadow for 3D effect
        g2d.setColor(new Color(0, 0, 0, 50));
        g2d.fillOval(x + 3, y + 3, size, size);

        // Draw main piece
        Color pieceColor = piece.getColor() == Piece.PieceColor.RED ? RED_PIECE : BLACK_PIECE;
        g2d.setColor(pieceColor);
        g2d.fillOval(x, y, size, size);

        // Draw piece border
        g2d.setColor(pieceColor.darker());
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(x, y, size, size);

        // Highlight if selected
        if (row == selectedRow && col == selectedCol) {
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(3));
            g2d.drawOval(x - 2, y - 2, size + 4, size + 4);
        }

        // Draw crown if king
        if (piece.isKing()) {
            drawCrown(g2d, x, y, size);
        }
    }

    /**
     * Draw crown symbol on king pieces
     */
    private void drawCrown(Graphics2D g2d, int x, int y, int size) {
        g2d.setColor(KING_CROWN);
        g2d.setFont(new Font("Arial", Font.BOLD, 32));
        FontMetrics fm = g2d.getFontMetrics();
        String crown = "♔";
        int textX = x + (size - fm.stringWidth(crown)) / 2;
        int textY = y + (size + fm.getAscent()) / 2 - 2;

        // Draw shadow
        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.drawString(crown, textX + 1, textY + 1);

        // Draw crown
        g2d.setColor(KING_CROWN);
        g2d.drawString(crown, textX, textY);
    }

    // ============================================================
    // CLICK HANDLING - REFACTORED
    // ============================================================

    /**
     * Handle mouse click on the board
     */
    private void handleClick(int x, int y) {
        int col = x / TILE_SIZE;
        int row = y / TILE_SIZE;

        if (!board.isValidPosition(row, col)) {
            return;
        }

        if (isMultiJumping) {
            handleMultiJumpClick(row, col);
        } else if (selectedPiece == null) {
            handlePieceSelection(row, col);
        } else {
            handlePieceMovement(row, col);
        }
    }

    /**
     * Handle click during multi-jump sequence
     */
    private void handleMultiJumpClick(int row, int col) {
        if (!gameRules.isJumpMove(selectedRow, selectedCol, row, col)) {
            showMessage("You must continue jumping!", "Invalid Move");
            return;
        }

        if (gameRules.movePiece(selectedRow, selectedCol, row, col)) {
            updateAfterMove(row, col);

            if (gameRules.canJumpAgain(row, col)) {
                continueMultiJump(row, col);
            } else {
                completeTurn();
            }
        } else {
            showMessage("Invalid jump!", "Invalid Move");
        }
    }

    /**
     * Handle piece selection
     */
    private void handlePieceSelection(int row, int col) {
        Piece clickedPiece = board.getPieceAt(row, col);

        if (clickedPiece != null && clickedPiece.getColor() == currentTurn) {
            selectPiece(clickedPiece, row, col);
        }
    }


    /**
     * Handle piece movement
     */
    private void handlePieceMovement(int row, int col) {
        boolean isJump = gameRules.isJumpMove(selectedRow, selectedCol, row, col);

        if (gameRules.movePiece(selectedRow, selectedCol, row, col)) {
            updateAfterMove(row, col);

            if (isJump && gameRules.canJumpAgain(row, col)) {
                continueMultiJump(row, col);
                // DON'T clear selection during multi-jump!
                return;
            } else {
                completeTurn();
            }
        } else {
            showMessage("Invalid move!", "Invalid Move");
        }

        // Only clear selection if NOT multi-jumping
        if (!isMultiJumping) {
            clearSelection();
        }
    }
    /**
     * Select a piece and calculate valid moves
     */
    private void selectPiece(Piece piece, int row, int col) {
        selectedPiece = piece;
        selectedRow = row;
        selectedCol = col;
        calculateValidMoves();
        repaint();
        updateStatusBar();
    }

    /**
     * Clear current selection
     */
    private void clearSelection() {
        selectedPiece = null;
        selectedRow = -1;
        selectedCol = -1;
        validMoves.clear();
        repaint();
    }

    /**
     * Calculate all valid moves for selected piece
     */
    private void calculateValidMoves() {
        validMoves.clear();

        if (selectedPiece == null) {
            return;
        }

        // Get available jumps (priority)
        ArrayList<int[]> jumps = gameRules.getAvailableJumps(selectedRow, selectedCol);
        if (!jumps.isEmpty()) {
            validMoves.addAll(jumps);
            return;
        }

        // Check if forced to jump
        if (gameRules.hasAnyJumpAvailable(currentTurn)) {
            return; // Can't show regular moves if jumps are available
        }

        // Get regular moves
        int[][] directions = selectedPiece.getValidDirections();
        for (int[] dir : directions) {
            int newRow = selectedRow + dir[0];
            int newCol = selectedCol + dir[1];

            if (board.isValidPosition(newRow, newCol) &&
                board.getPieceAt(newRow, newCol) == null &&
                (newRow + newCol) % 2 == 1) {
                validMoves.add(new int[]{newRow, newCol});
            }
        }
    }

    /**
     * Update state after a successful move
     */
    private void updateAfterMove(int row, int col) {
        selectedRow = row;
        selectedCol = col;
        selectedPiece = board.getPieceAt(row, col);
    }

    /**
     * Continue multi-jump sequence
     */
    private void continueMultiJump(int row, int col) {
        isMultiJumping = true;
        calculateValidMoves();
        repaint();
        updateStatusBar();
    }

    /**
     * Complete the current turn
     */
    private void completeTurn() {
        clearSelection();
        switchTurn();
        checkWinCondition();

        // Trigger AI move if needed
        if (isAIGame && currentTurn == Piece.PieceColor.BLACK && computerPlayer != null) {
            scheduleAIMove();
        }

        updateStatusBar();
    }

    // ============================================================
    // GAME FLOW METHODS
    // ============================================================

    /**
     * Switch to the next player's turn
     */
    private void switchTurn() {
        isMultiJumping = false;
        currentTurn = (currentTurn == Piece.PieceColor.RED)
                      ? Piece.PieceColor.BLACK
                      : Piece.PieceColor.RED;
    }

    /**
     * Schedule AI move with delay
     */
    private void scheduleAIMove() {
        Timer aiTimer = new Timer(800, evt -> {
            computerPlayer.makeMove(board, gameRules);
            currentTurn = Piece.PieceColor.RED;
            repaint();
            updateStatusBar();
            checkWinCondition();
        });
        aiTimer.setRepeats(false);
        aiTimer.start();
    }

    /**
     * Check if game is over and announce winner
     */
    private void checkWinCondition() {
        Piece.PieceColor winner = gameRules.checkGameOver(currentTurn);

        if (winner != null) {
            announceWinner(winner);
        }
    }

    /**
     * Display winner and update stats
     */
    private void announceWinner(Piece.PieceColor winner) {
        String winnerName = (winner == Piece.PieceColor.RED) ? "RED" : "BLACK";

        // Update stats if playing vs AI
        if (isAIGame) {
            if (winner == Piece.PieceColor.RED) {
                userService.recordWin(currentUser.getId());
            } else {
                userService.recordLoss(currentUser.getId());
            }
            currentUser = userService.getUserById(currentUser.getId());
        }

        String message = String.format("🎉 %s WINS! 🎉\n\n%s",
            winnerName,
            isAIGame ? "Stats updated!" : "Great game!");

        JOptionPane.showMessageDialog(this, message, "Game Over",
                                     JOptionPane.INFORMATION_MESSAGE);
    }

    // ============================================================
    // BUTTON ACTIONS
    // ============================================================

    /**
     * Toggle between AI and human opponent
     */
    private void toggleAIMode(JButton button) {
        isAIGame = !isAIGame;

        if (isAIGame) {
            computerPlayer = new ComputerPlayer(Piece.PieceColor.BLACK);
            button.setText("👥 Play vs Human");
        } else {
            computerPlayer = null;
            button.setText("🤖 Play vs AI");
        }

        restartGame();
        updateStatusBar();
    }

    /**
     * Restart the game
     */
    private void restartGame() {
        board.initializeBoard();
        clearSelection();
        currentTurn = Piece.PieceColor.RED;
        isMultiJumping = false;
        repaint();
        updateStatusBar();
    }

    /**
     * Show player statistics
     */
    private void showStats() {
        currentUser = userService.getUserById(currentUser.getId());

        String stats = String.format(
            "📊 Player Statistics 📊\n\n" +
            "Player: %s\n\n" +
            "🏆 Wins: %d\n" +
            "❌ Losses: %d\n" +
            "🎮 Games Played: %d\n" +
            "📈 Win Rate: %.1f%%",
            currentUser.getUsername(),
            currentUser.getWins(),
            currentUser.getLosses(),
            currentUser.getGamesPlayed(),
            currentUser.getWinRate()
        );

        JOptionPane.showMessageDialog(this, stats, "Your Stats",
                                     JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Show a message dialog
     */
    private void showMessage(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title,
                                     JOptionPane.WARNING_MESSAGE);
    }
}