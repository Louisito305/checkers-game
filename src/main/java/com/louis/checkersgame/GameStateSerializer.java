package com.louis.checkersgame;

/**
 * Helper class to serialize/deserialize game state to/from String
 */
public class GameStateSerializer {

    /**
     * Serialize board to a compact string format
     * Format: Each square is represented by 2 characters:
     * "  " = empty, "rp" = red piece, "bp" = black piece,
     * "rk" = red king, "bk" = black king
     */
    public static String serializeBoard(Board board) {
        StringBuilder sb = new StringBuilder();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board.getPieceAt(row, col);

                if (piece == null) {
                    sb.append("  ");
                } else {
                    char colorChar = piece.getColor() == Piece.PieceColor.RED ? 'r' : 'b';
                    char typeChar = piece.isKing() ? 'k' : 'p';
                    sb.append(colorChar).append(typeChar);
                }

                if (col < 7) {
                    sb.append(",");
                }
            }
            if (row < 7) {
                sb.append(";");
            }
        }

        return sb.toString();
    }

    /**
     * Deserialize board from string format
     */
    public static void deserializeBoard(Board board, String boardState) {
        board.clear();

        String[] rows = boardState.split(";");
        for (int row = 0; row < rows.length && row < 8; row++) {
            String[] cols = rows[row].split(",");
            for (int col = 0; col < cols.length && col < 8; col++) {
                String cell = cols[col].trim();

                if (cell.length() == 2 && !cell.equals("  ")) {
                    char colorChar = cell.charAt(0);
                    char typeChar = cell.charAt(1);

                    Piece.PieceColor color = colorChar == 'r'
                        ? Piece.PieceColor.RED
                        : Piece.PieceColor.BLACK;

                    Piece piece;
                    if (typeChar == 'k') {
                        piece = new King(color, row, col);
                    } else {
                        piece = new Piece(color, row, col);
                    }

                    board.setPieceAt(row, col, piece);
                }
            }
        }
    }
}