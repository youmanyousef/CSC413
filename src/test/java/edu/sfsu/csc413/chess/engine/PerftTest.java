/** This test was created with the help of AI. */
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Move;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Perft (performance test) suites verifying legal move generation, castling,
 * en passant, promotions, pins, and undo across standard benchmark positions.
 */
class PerftTest {

    private long perft(Game game, int depth) {
        if (depth == 0) {
            return 1;
        }
        List<Move> moves = game.legalMoves();
        if (depth == 1) {
            return moves.size();
        }
        long nodes = 0;
        for (Move move : moves) {
            game.play(move);
            nodes += perft(game, depth - 1);
            game.undoLastMove();
        }
        return nodes;
    }

    @Test
    @DisplayName("starting position perft depths 1 to 4")
    void startingPosition() {
        Game game = Game.fromFen(BoardFactory.START_FEN);

        assertEquals(20L, perft(game, 1));
        assertEquals(400L, perft(game, 2));
        assertEquals(8_902L, perft(game, 3));
        assertEquals(197_281L, perft(game, 4));
    }

    @Test
    @DisplayName("Kiwipete position perft depths 1 to 3")
    void kiwipete() {
        Game game = Game.fromFen(
                "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq -");

        assertEquals(48L, perft(game, 1));
        assertEquals(2_039L, perft(game, 2));
        assertEquals(97_862L, perft(game, 3));
    }

    @Test
    @DisplayName("endgame en-passant and pin position (position 3) perft depths 1 to 4")
    void positionThree() {
        Game game = Game.fromFen("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1");

        assertEquals(14L, perft(game, 1));
        assertEquals(191L, perft(game, 2));
        assertEquals(2_812L, perft(game, 3));
        assertEquals(43_238L, perft(game, 4));
    }
}
