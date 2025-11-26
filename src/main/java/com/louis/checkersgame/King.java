package com.louis.checkersgame;

public class King extends Piece {

    // Constructor
    public King(PieceColor color, int row, int col) {
        super(color, row, col);
    }

    // Kings can move in all 4 diagonal directions (overridden behavior)
    @Override
    public boolean isKing() {
        return true;
    }

    // Kings can move backwards - this method will help with movement logic
    public boolean canMoveBackwards() {
        return true;
    }

    // Get all valid directions a King can move
    public int[][] getValidDirections() {
        // Kings can move in all 4 diagonal directions
        return new int[][]{
            {-1, -1}, {-1, 1},  // Up-left, Up-right
            {1, -1}, {1, 1}     // Down-left, Down-right
        };
    }

    // Get all valid jump directions for a King
    public int[][] getValidJumpDirections() {
        // Kings can jump in all 4 diagonal directions
        return new int[][]{
            {-2, -2}, {-2, 2},  // Up-left, Up-right
            {2, -2}, {2, 2}     // Down-left, Down-right
        };
    }
}