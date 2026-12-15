/** This class was created with the help of AI. */
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

/**
 * Loads {@link Game} instances from FEN (Forsyth-Edwards Notation) strings.
 */
public final class Fen {

    private Fen() {
    }

    /**
     * Builds a game from FEN, loading piece placement, side to move,
     * castling rights, and en passant target square.
     *
     * @throws IllegalArgumentException if the FEN is malformed
     */
    public static Game load(String fen) {
        if (fen == null || fen.isBlank()) {
            throw new IllegalArgumentException("FEN is empty");
        }
        String[] fields = fen.trim().split("\\s+");
        Board board = BoardFactory.fromFen(fields[0]);

        boolean isDuckChess = fen.contains("d");

        Color side = Color.WHITE;
        if (fields.length >= 2) {
            side = switch (fields[1]) {
                case "w" -> Color.WHITE;
                case "b" -> Color.BLACK;
                default -> throw new IllegalArgumentException(
                        "Invalid FEN side to move: " + fields[1]);
            };
        }

        boolean[] wCastle = {true, true};
        boolean[] bCastle = {true, true};
        if (fields.length >= 3) {
            String castling = fields[2];
            if (castling.equals("-")) {
                wCastle[0] = false;
                wCastle[1] = false;
                bCastle[0] = false;
                bCastle[1] = false;
            } else {
                for (char c : castling.toCharArray()) {
                    if (c != 'K' && c != 'Q' && c != 'k' && c != 'q') {
                        throw new IllegalArgumentException(
                                "Invalid FEN castling rights: " + castling);
                    }
                }
                wCastle[0] = castling.indexOf('K') >= 0;
                wCastle[1] = castling.indexOf('Q') >= 0;
                bCastle[0] = castling.indexOf('k') >= 0;
                bCastle[1] = castling.indexOf('q') >= 0;
            }
        }

        Position enPassant = null;
        if (fields.length >= 4 && !fields[3].equals("-")) {
            enPassant = Position.parse(fields[3]);
        }

        if (isDuckChess) {
            return new DuckGame(board, side, wCastle, bCastle, enPassant);
        }

        return new Game(board, side, wCastle, bCastle, enPassant);
        
    }
}
