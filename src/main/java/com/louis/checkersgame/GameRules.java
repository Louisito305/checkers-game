
package com.louis.checkersgame;

import java.util.ArrayList;

/**
 * GameRules class - Contains all the checkers game logic and rules.
 * This class handles move validation, jumping, king promotion, etc.
 * It operates on a Board object but doesn't store game state itself.
 */
public class GameRules {

    private Board board;

    // Constructor
    public GameRules(Board board) {
        this.board = board;
    }

    /**
     * Check if a move from one position to another is a jump move (2 squares)
     * @return true if this is a jump move
     */
    public boolean isJumpMove(int fromRow, int fromCol, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - fromRow);
        int colDiff = Math.abs(toCol - fromCol);
        return (rowDiff == 2 && colDiff == 2);
    }

    /**
     * Attempts to move a piece from one position to another.
     * Validates the move according to checkers rules.
     * @return true if move was successful, false otherwise
     */
    public boolean movePiece(int fromRow, int fromCol, int toRow, int toCol) {
        // Validate positions
        if (!board.isValidPosition(fromRow, fromCol) || !board.isValidPosition(toRow, toCol)) {
            return false;
        }

        Piece piece = board.getPieceAt(fromRow, fromCol);
        if (piece == null) {
            return false;
        }

        // Destination must be empty
        if (board.getPieceAt(toRow, toCol) != null) {
            return false;
        }

        // Must move to a dark square (where row + col is odd)
        if ((toRow + toCol) % 2 == 0) {
            return false;
        }

        int rowDiff = toRow - fromRow;
        int colDiff = Math.abs(toCol - fromCol);

        // Must move diagonally
        if (Math.abs(rowDiff) != colDiff) {
            return false;
        }

        // Check direction based on piece type (uses polymorphism!)
        if (!piece.isValidDirection(rowDiff)) {
            return false;
        }

        // Normal move (1 square diagonal)
        if (Math.abs(rowDiff) == 1) {
            // Check if player has any jumps available - if so, they MUST jump
            if (hasAnyJumpAvailable(piece.getColor())) {
                System.out.println("You must jump when a jump is available!");
                return false;
            }

            // Execute the move
            board.setPieceAt(toRow, toCol, piece);
            board.removePieceAt(fromRow, fromCol);
            piece.setPosition(toRow, toCol);
            checkAndPromoteKing(piece, toRow, toCol);
            return true;
        }

        // Jump move (2 squares diagonal)
        if (Math.abs(rowDiff) == 2) {
            int middleRow = (fromRow + toRow) / 2;
            int middleCol = (fromCol + toCol) / 2;
            Piece jumpedPiece = board.getPieceAt(middleRow, middleCol);

            // Must be jumping over an opponent's piece
            if (jumpedPiece == null || jumpedPiece.getColor() == piece.getColor()) {
                return false;
            }

            // Execute the jump
            board.setPieceAt(toRow, toCol, piece);
            board.removePieceAt(fromRow, fromCol);
            board.removePieceAt(middleRow, middleCol); // Remove jumped piece
            piece.setPosition(toRow, toCol);
            checkAndPromoteKing(piece, toRow, toCol);
            return true;
        }

        return false;
    }

    /**
     * Check if piece should be promoted to king and perform promotion
     */
    private void checkAndPromoteKing(Piece piece, int row, int col) {
        // Don't promote if already a king
        if (piece.isKing()) {
            return;
        }

        // Check if piece reached the opposite end
        boolean shouldPromote = false;
        if (piece.getColor() == Piece.PieceColor.RED && row == board.getSize() - 1) {
            shouldPromote = true;
            System.out.println("RED piece promoted to King!");
        } else if (piece.getColor() == Piece.PieceColor.BLACK && row == 0) {
            shouldPromote = true;
            System.out.println("BLACK piece promoted to King!");
        }

        // Replace the regular piece with a King
        if (shouldPromote) {
            King king = new King(piece.getColor(), row, col);
            board.setPieceAt(row, col, king);
        }
    }

    /**
     * Check if a specific piece has any jump moves available
     */
    public boolean hasJumpAvailable(int row, int col) {
        Piece piece = board.getPieceAt(row, col);
        if (piece == null) {
            return false;
        }

        // Use the piece's valid jump directions
        int[][] jumpDirections = piece.getValidJumpDirections();

        for (int[] dir : jumpDirections) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            int middleRow = row + dir[0] / 2;
            int middleCol = col + dir[1] / 2;

            // Skip if out of bounds
            if (!board.isValidPosition(newRow, newCol)) {
                continue;
            }

            // Skip if destination is not empty
            if (board.getPieceAt(newRow, newCol) != null) {
                continue;
            }

            // Skip if not a dark square
            if ((newRow + newCol) % 2 == 0) {
                continue;
            }

            // Check if there's an opponent piece to jump over
            Piece middlePiece = board.getPieceAt(middleRow, middleCol);
            if (middlePiece != null && middlePiece.getColor() != piece.getColor()) {
                return true; // Found a valid jump!
            }
        }

        return false;
    }

    /**
     * Check if any piece of the given color has a jump available
     */
    public boolean hasAnyJumpAvailable(Piece.PieceColor color) {
        for (int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece != null && piece.getColor() == color) {
                    if (hasJumpAvailable(row, col)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Check if a piece at a given position can make another jump (for multi-jumps)
     */
    public boolean canJumpAgain(int row, int col) {
        return hasJumpAvailable(row, col);
    }

    /**
     * Get all valid jump destinations for a piece
     * @return ArrayList of {row, col} pairs
     */
    public ArrayList<int[]> getAvailableJumps(int row, int col) {
        ArrayList<int[]> jumps = new ArrayList<>();
        Piece piece = board.getPieceAt(row, col);
        if (piece == null) {
            return jumps;
        }

        // Use the piece's valid jump directions
        int[][] jumpDirections = piece.getValidJumpDirections();

        for (int[] dir : jumpDirections) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            int middleRow = row + dir[0] / 2;
            int middleCol = col + dir[1] / 2;

            if (!board.isValidPosition(newRow, newCol)) {
                continue;
            }

            if (board.getPieceAt(newRow, newCol) != null) {
                continue;
            }

            if ((newRow + newCol) % 2 == 0) {
                continue;
            }

            Piece middlePiece = board.getPieceAt(middleRow, middleCol);
            if (middlePiece != null && middlePiece.getColor() != piece.getColor()) {
                jumps.add(new int[]{newRow, newCol});
            }
        }

        return jumps;
    }

    /**
     * Check if a player has any valid moves left
     */
    public boolean hasAnyValidMoves(Piece.PieceColor color) {
        // First check for jumps
        if (hasAnyJumpAvailable(color)) {
            return true;
        }

        // Then check for normal moves
        for (int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece != null && piece.getColor() == color) {
                    // Use the piece's valid move directions
                    int[][] directions = piece.getValidDirections();

                    for (int[] dir : directions) {
                        int newRow = row + dir[0];
                        int newCol = col + dir[1];

                        // Skip if out of bounds
                        if (!board.isValidPosition(newRow, newCol)) {
                            continue;
                        }

                        // Skip if not empty
                        if (board.getPieceAt(newRow, newCol) != null) {
                            continue;
                        }

                        // Skip if not dark square
                        if ((newRow + newCol) % 2 == 0) {
                            continue;
                        }

                        return true; // Found at least one valid move
                    }
                }
            }
        }
        return false;
    }

    /**
     * Check if the game is over and return the winner
     * @param currentPlayer The player whose turn it is
     * @return The winning color, or null if game is not over
     */
    public Piece.PieceColor checkGameOver(Piece.PieceColor currentPlayer) {
        // Win Condition 1: Current player has no pieces left
        if (board.countPieces(currentPlayer) == 0) {
            // Opponent wins
            return getOpponentColor(currentPlayer);
        }

        // Win Condition 2: Current player has no valid moves (blocked/stalemate)
        if (!hasAnyValidMoves(currentPlayer)) {
            // Opponent wins
            return getOpponentColor(currentPlayer);
        }

        // Game is not over yet
        return null;
    }

    /**
     * Helper method to get the opponent's color
     */
    private Piece.PieceColor getOpponentColor(Piece.PieceColor color) {
        return (color == Piece.PieceColor.RED)
            ? Piece.PieceColor.BLACK
            : Piece.PieceColor.RED;
    }

    /**
     * Check if a specific player has lost the game
     * @param color The color to check
     * @return true if this player has lost
     */
    public boolean hasPlayerLost(Piece.PieceColor color) {
        return board.countPieces(color) == 0 || !hasAnyValidMoves(color);
    }

    /**
     * Get game status as a descriptive string
     * @param currentPlayer The player whose turn it is
     * @return Status message
     */
    public String getGameStatus(Piece.PieceColor currentPlayer) {
        int redPieces = board.countPieces(Piece.PieceColor.RED);
        int blackPieces = board.countPieces(Piece.PieceColor.BLACK);

        StringBuilder status = new StringBuilder();
        status.append("RED: ").append(redPieces).append(" pieces | ");
        status.append("BLACK: ").append(blackPieces).append(" pieces | ");
        status.append("Turn: ").append(currentPlayer);

        Piece.PieceColor winner = checkGameOver(currentPlayer);
        if (winner != null) {
            status.append(" | GAME OVER - ").append(winner).append(" WINS!");
        }

        return status.toString();
    }
}
