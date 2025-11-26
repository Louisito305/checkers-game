
package com.louis.checkersgame;

import java.util.ArrayList;
import java.util.Random;

public class ComputerPlayer {

    private Piece.PieceColor aiColor;
    private Random random;

    public ComputerPlayer(Piece.PieceColor color) {
        this.aiColor = color;
        this.random = new Random();
    }

    // Main method - AI makes a move on the board
    public void makeMove(Board board, GameRules gameRules) {
        System.out.println("AI is thinking...");

        ArrayList<Move> possibleJumps = getAllJumps(board, gameRules);

        if (!possibleJumps.isEmpty()) {
            Move bestJump = selectBestJump(board, possibleJumps);
            executeMove(board, gameRules, bestJump);
            handleMultiJump(board, gameRules, bestJump.toRow, bestJump.toCol);
        } else {
            ArrayList<Move> possibleMoves = getAllNormalMoves(board);

            if (!possibleMoves.isEmpty()) {
                Move bestMove = selectBestMove(board, possibleMoves);
                executeMove(board, gameRules, bestMove);
            } else {
                System.out.println("AI has no valid moves!");
            }
        }
    }

    // Enhanced jump selection with lookahead
    private Move selectBestJump(Board board, ArrayList<Move> jumps) {
        Move bestJump = jumps.get(0);
        int bestScore = scoreJump(board, bestJump);

        for (Move jump : jumps) {
            int score = scoreJump(board, jump);
            if (score > bestScore) {
                bestScore = score;
                bestJump = jump;
            }
        }

        System.out.println("AI selected jump with score: " + bestScore);
        return bestJump;
    }


    // Enhanced jump scoring
    private int scoreJump(Board board, Move move) {
        int score = 150; // Increased base score for jumps

        Piece piece = board.getPieceAt(move.fromRow, move.fromCol);
        if (piece == null) return 0;

        // HUGE bonus for kinging
        if (aiColor == Piece.PieceColor.BLACK && move.toRow == 0) {
            score += 100;
        } else if (aiColor == Piece.PieceColor.RED && move.toRow == 7) {
            score += 100;
        }

        // Kings are more valuable - protect them
        if (piece.isKing()) {
            score += 15;
        }

        // Multi-jump sequences are extremely valuable
        // Note: We can't check for multi-jumps during scoring since we haven't made the move yet
        // This is a simplified check - just check if destination is near enemy pieces
        score += estimateJumpPotential(board, move);

        // Prefer center control
        score += getCenterControlScore(move.toRow, move.toCol) * 2;

        // Advanced: Check if this jump puts us in danger
        if (wouldBeInDangerAfterMove(board, move)) {
            score -= 40;
        }

        // Prefer jumping opponent's kings
        int midRow = (move.fromRow + move.toRow) / 2;
        int midCol = (move.fromCol + move.toCol) / 2;
        Piece captured = board.getPieceAt(midRow, midCol);
        if (captured != null && captured.isKing()) {
            score += 80; // Capturing kings is huge!
        }

        return score;
    }

    // Estimate if there might be more jumps available after this move
    private int estimateJumpPotential(Board board, Move move) {
        Piece.PieceColor opponent = (aiColor == Piece.PieceColor.RED)
            ? Piece.PieceColor.BLACK : Piece.PieceColor.RED;

        // Check if there are opponent pieces nearby the destination
        int[][] directions = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        int potential = 0;

        for (int[] dir : directions) {
            int adjRow = move.toRow + dir[0];
            int adjCol = move.toCol + dir[1];

            if (!board.isValidPosition(adjRow, adjCol)) continue;

            Piece adjPiece = board.getPieceAt(adjRow, adjCol);
            if (adjPiece != null && adjPiece.getColor() == opponent) {
                // Check if there's space to jump over this piece
                int jumpRow = adjRow + dir[0];
                int jumpCol = adjCol + dir[1];
                if (board.isValidPosition(jumpRow, jumpCol) &&
                    board.getPieceAt(jumpRow, jumpCol) == null) {
                    potential += 60; // Potential multi-jump!
                }
            }
        }

        return potential;
    }

    // Enhanced move selection with better strategy
    private Move selectBestMove(Board board, ArrayList<Move> moves) {
        Move bestMove = moves.get(0);
        int bestScore = scoreMove(board, bestMove);

        for (Move move : moves) {
            int score = scoreMove(board, move);
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        System.out.println("AI selected move with score: " + bestScore);
        return bestMove;
    }

    // Enhanced scoring system
    private int scoreMove(Board board, Move move) {
        int score = 0;
        Piece piece = board.getPieceAt(move.fromRow, move.fromCol);
        if (piece == null) return 0;

        // PRIORITY 1: Kinging is critical
        if (aiColor == Piece.PieceColor.BLACK) {
            int rowsToKing = move.toRow;
            score += (7 - rowsToKing) * 15; // Stronger push toward kinging
            if (move.toRow == 0) {
                score += 150; // HUGE bonus for becoming king
            }
        } else if (aiColor == Piece.PieceColor.RED) {
            int rowsToKing = 7 - move.toRow;
            score += (7 - rowsToKing) * 15;
            if (move.toRow == 7) {
                score += 150;
            }
        }

        // PRIORITY 2: Protect valuable pieces (kings)
        if (piece.isKing()) {
            score += 30;
            // Kings should stay active but safe
            if (isPositionSafe(board, move.toRow, move.toCol, aiColor)) {
                score += 20;
            }
        }

        // PRIORITY 3: Control the center (tactical advantage)
        score += getCenterControlScore(move.toRow, move.toCol) * 2;

        // Bonus for diagonal rows (harder to be trapped)
        if (move.toRow >= 2 && move.toRow <= 5) {
            score += 15;
        }

        // PRIORITY 4: Avoid edges (easier to trap)
        if (move.toCol == 0 || move.toCol == 7) {
            score -= 25;
        }
        if (move.toRow == 0 || move.toRow == 7) {
            if (piece.isKing()) {
                score -= 10; // Kings on back row are less useful
            }
        }

        // PRIORITY 5: Defensive play - avoid danger
        if (wouldBeInDangerAfterMove(board, move)) {
            score -= 60; // Heavy penalty for risky moves
        }

        // PRIORITY 6: Formation - stay grouped (harder to attack)
        score += getFormationBonus(board, move);

        // PRIORITY 7: Offensive positioning - set up attacks
        score += getAttackPotential(board, move);

        return score;
    }

    // Calculate center control bonus
    private int getCenterControlScore(int row, int col) {
        // Center 4x4 area is most valuable
        if (row >= 2 && row <= 5 && col >= 2 && col <= 5) {
            return 20;
        }
        // Center columns still good
        if (col >= 2 && col <= 5) {
            return 10;
        }
        return 0;
    }

    // Check if position would be safe after move
    private boolean isPositionSafe(Board board, int row, int col, Piece.PieceColor color) {
        // Check if any opponent piece threatens this position
        Piece.PieceColor opponent = (color == Piece.PieceColor.RED)
            ? Piece.PieceColor.BLACK : Piece.PieceColor.RED;

        int[][] threatPositions = {
            {row - 2, col - 2}, {row - 2, col + 2},
            {row + 2, col - 2}, {row + 2, col + 2}
        };

        for (int[] pos : threatPositions) {
            if (!board.isValidPosition(pos[0], pos[1])) continue;

            Piece threat = board.getPieceAt(pos[0], pos[1]);
            if (threat != null && threat.getColor() == opponent) {
                int midRow = (row + pos[0]) / 2;
                int midCol = (col + pos[1]) / 2;
                if (board.getPieceAt(midRow, midCol) == null) {
                    return false; // Threatened position
                }
            }
        }
        return true;
    }

    // Check if move puts us in danger
    private boolean wouldBeInDangerAfterMove(Board board, Move move) {
        return !isPositionSafe(board, move.toRow, move.toCol, aiColor);
    }

    // Formation bonus - reward staying grouped
    private int getFormationBonus(Board board, Move move) {
        int bonus = 0;
        int[][] adjacentPos = {
            {move.toRow - 1, move.toCol - 1}, {move.toRow - 1, move.toCol + 1},
            {move.toRow + 1, move.toCol - 1}, {move.toRow + 1, move.toCol + 1}
        };

        for (int[] pos : adjacentPos) {
            if (!board.isValidPosition(pos[0], pos[1])) continue;

            Piece ally = board.getPieceAt(pos[0], pos[1]);
            if (ally != null && ally.getColor() == aiColor) {
                bonus += 8; // Reward staying near allies
            }
        }
        return bonus;
    }

    // Check attack potential from this position
    private int getAttackPotential(Board board, Move move) {
        int potential = 0;

        // Check if we can threaten opponent pieces from this position
        int[][] attackPos = {
            {move.toRow + 2, move.toCol + 2}, {move.toRow + 2, move.toCol - 2},
            {move.toRow - 2, move.toCol + 2}, {move.toRow - 2, move.toCol - 2}
        };

        Piece.PieceColor opponent = (aiColor == Piece.PieceColor.RED)
            ? Piece.PieceColor.BLACK : Piece.PieceColor.RED;

        for (int[] pos : attackPos) {
            if (!board.isValidPosition(pos[0], pos[1])) continue;

            int midRow = (move.toRow + pos[0]) / 2;
            int midCol = (move.toCol + pos[1]) / 2;

            Piece target = board.getPieceAt(midRow, midCol);
            if (target != null && target.getColor() == opponent &&
                board.getPieceAt(pos[0], pos[1]) == null) {
                potential += 25; // Can threaten this piece
                if (target.isKing()) {
                    potential += 15; // Threatening a king is even better
                }
            }
        }
        return potential;
    }

    private void handleMultiJump(Board board, GameRules gameRules, int row, int col) {
        while (gameRules.canJumpAgain(row, col)) {
            ArrayList<Move> nextJumps = getJumpsForPiece(board, gameRules, row, col);
            if (nextJumps.isEmpty()) {
                break;
            }

            Move bestJump = selectBestJump(board, nextJumps);
            System.out.println("AI multi-jumping from (" + row + ", " + col + ") to ("
                             + bestJump.toRow + ", " + bestJump.toCol + ")");
            executeMove(board, gameRules, bestJump);
            row = bestJump.toRow;
            col = bestJump.toCol;
        }
    }

    private void executeMove(Board board, GameRules gameRules, Move move) {
        System.out.println("AI moving from (" + move.fromRow + ", " + move.fromCol + ") to ("
                         + move.toRow + ", " + move.toCol + ")");
        gameRules.movePiece(move.fromRow, move.fromCol, move.toRow, move.toCol);
    }

    private ArrayList<Move> getAllJumps(Board board, GameRules gameRules) {
        ArrayList<Move> jumps = new ArrayList<>();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece != null && piece.getColor() == aiColor) {
                    jumps.addAll(getJumpsForPiece(board, gameRules, row, col));
                }
            }
        }

        return jumps;
    }

    private ArrayList<Move> getJumpsForPiece(Board board, GameRules gameRules, int row, int col) {
        ArrayList<Move> jumps = new ArrayList<>();
        ArrayList<int[]> jumpDestinations = gameRules.getAvailableJumps(row, col);

        for (int[] dest : jumpDestinations) {
            jumps.add(new Move(row, col, dest[0], dest[1]));
        }

        return jumps;
    }

    private ArrayList<Move> getAllNormalMoves(Board board) {
        ArrayList<Move> moves = new ArrayList<>();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece != null && piece.getColor() == aiColor) {
                    moves.addAll(getNormalMovesForPiece(board, row, col, piece));
                }
            }
        }

        return moves;
    }

    private ArrayList<Move> getNormalMovesForPiece(Board board, int row, int col, Piece piece) {
        ArrayList<Move> moves = new ArrayList<>();

        int[][] directions = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

        for (int[] dir : directions) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];

            if (board.isValidPosition(newRow, newCol) && board.getPieceAt(newRow, newCol) == null) {
                if (!piece.isKing()) {
                    if (aiColor == Piece.PieceColor.RED && dir[0] < 0) {
                        continue;
                    }
                    if (aiColor == Piece.PieceColor.BLACK && dir[0] > 0) {
                        continue;
                    }
                }

                if ((newRow + newCol) % 2 == 1) {
                    moves.add(new Move(row, col, newRow, newCol));
                }
            }
        }

        return moves;
    }

    private static class Move {
        int fromRow, fromCol, toRow, toCol;

        Move(int fromRow, int fromCol, int toRow, int toCol) {
            this.fromRow = fromRow;
            this.fromCol = fromCol;
            this.toRow = toRow;
            this.toCol = toCol;
        }
    }
}