
package com.louis.checkersgame;

/**
 * Board class - Represents the 8x8 checkers board as a data structure.
 * This class ONLY handles storing and accessing pieces.
 * All game rules and logic are in GameRules.java
 */
public class Board {
    
    // Board represented as an 8x8 2D array
    private Piece[][] board;
    
    // Board size is constant
    private static final int BOARD_SIZE = 8;
    
    // Constructor - creates empty board
    public Board() {
        this.board = new Piece[BOARD_SIZE][BOARD_SIZE];
    }
    
    // Returns board size
    public int getSize() {
        return BOARD_SIZE;
    }
    
    // Returns the 2D array representing the board
    public Piece[][] getBoard() {
        return board;
    }
    
    // Gets the piece at a specific position
    public Piece getPieceAt(int row, int col) {
        if (!isValidPosition(row, col)) {
            return null;
        }
        return board[row][col];
    }
    
    // Places a piece at a specific position
    public void setPieceAt(int row, int col, Piece piece) {
        if (isValidPosition(row, col)) {
            board[row][col] = piece;
            // Update the piece's position to match where it's being placed
            if (piece != null) {
                piece.setPosition(row, col);
            }
        }
    }
    
    // Removes a piece from a specific position and returns it
    public Piece removePieceAt(int row, int col) {
        if (!isValidPosition(row, col)) {
            return null;
        }
        Piece removedPiece = board[row][col];
        board[row][col] = null;
        return removedPiece;
    }
    
    // Checks if a position is within the board boundaries
    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }
    
    // Clears the entire board
    public void clear() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                board[row][col] = null;
            }
        }
    }
    
    // Initializes the board with pieces in their starting positions
    public void initializeBoard() {
        // Clear board first
        clear();
        
        // Place RED pieces (rows 0-2)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                // Only place pieces on dark squares (where row + col is odd)
                if ((row + col) % 2 == 1) {
                    board[row][col] = new Piece(Piece.PieceColor.RED, row, col);
                }
            }
        }
        
        // Place BLACK pieces (rows 5-7)
        for (int row = 5; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                // Only place pieces on dark squares
                if ((row + col) % 2 == 1) {
                    board[row][col] = new Piece(Piece.PieceColor.BLACK, row, col);
                }
            }
        }
    }
    
    // Count how many pieces a player has left
    public int countPieces(Piece.PieceColor color) {
        int count = 0;
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Piece piece = board[row][col];
                if (piece != null && piece.getColor() == color) {
                    count++;
                }
            }
        }
        return count;
    }
}