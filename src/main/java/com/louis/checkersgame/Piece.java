
package com.louis.checkersgame;

public class Piece {

    public enum PieceColor {
        RED,
        BLACK
    }

    // color of the piece
    private PieceColor color;
    // current row position
    private int row;
    // current column position
    private int col;

    // Constructor
    public Piece(PieceColor color, int row, int col) {
        this.color = color;
        this.row = row;
        this.col = col;
    }

    // get color of piece
    public PieceColor getColor() {
        return color;
    }

    // Regular pieces are not kings (will be overridden in King class)
    public boolean isKing() {
        return false;
    }

    // Regular pieces can only move forward
    public boolean canMoveBackwards() {
        return false;
    }

    // Get valid move directions for a regular piece
    public int[][] getValidDirections() {
        // Regular pieces move based on color
        if (color == PieceColor.RED) {
            // RED moves down (positive row direction)
            return new int[][]{{1, -1}, {1, 1}};
        } else {
            // BLACK moves up (negative row direction)
            return new int[][]{{-1, -1}, {-1, 1}};
        }
    }

    // Get valid jump directions for a regular piece
    public int[][] getValidJumpDirections() {
        // Regular pieces jump based on color
        if (color == PieceColor.RED) {
            // RED jumps down
            return new int[][]{{2, -2}, {2, 2}};
        } else {
            // BLACK jumps up
            return new int[][]{{-2, -2}, {-2, 2}};
        }
    }

    // gets current row position
    public int getRow() {
        return row;
    }

    // gets current column position
    public int getCol() {
        return col;
    }

    public void setPosition(int newRow, int newCol) {
        this.row = newRow;
        this.col = newCol;
    }

    // Check if a move is in a valid direction for this piece
    public boolean isValidDirection(int rowDiff) {
        if (isKing()) {
            return true; // Kings can move in any direction
        }
        // Regular pieces check their color
        if (color == PieceColor.RED) {
            return rowDiff > 0; // RED moves down (positive)
        } else {
            return rowDiff < 0; // BLACK moves up (negative)
        }
    }
}