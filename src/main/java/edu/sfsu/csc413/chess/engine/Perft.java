/** This class was created with the help of AI. */
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;

import java.util.List;
import java.util.Objects;

/**
 * Counts legal move-tree leaf nodes (perft) for a {@link Game} position.
 */
public final class Perft {

    private Perft() {
    }

    /**
     * Counts the number of leaf nodes in the legal move tree from {@code game}
     * at the given {@code depth}. Plays and undoes moves on {@code game},
     * leaving the board, side to move, and history restored when finished.
     *
     * @throws IllegalArgumentException if {@code depth} is negative
     */
    public static long count(Game game, int depth) {
        Objects.requireNonNull(game, "game must not be null");
        if (depth < 0) {
            throw new IllegalArgumentException("Depth must be non-negative: " + depth);
        }
        if (depth == 0) {
            return 1L;
        }
        List<Move> moves = game.legalMoves();
        if (depth == 1) {
            return moves.size();
        }
        long nodes = 0;
        for (Move move : moves) {
            game.play(move);
            nodes += count(game, depth - 1);
            game.undoLastMove();
        }
        return nodes;
    }
}
