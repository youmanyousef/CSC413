/** This test was created with the help of AI. */
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Color;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Perft (performance test) suites verifying legal move generation, castling,
 * en passant, promotions, pins, and undo across standard benchmark positions.
 */
class PerftTest {

    @Test
    @DisplayName("starting position perft depths 1 to 4")
    void startingPosition() {
        Game game = Fen.load(BoardFactory.START_FEN);
        String boardBefore = game.board().toString();

        assertEquals(20L, Perft.count(game, 1));
        assertEquals(400L, Perft.count(game, 2));
        assertEquals(8_902L, Perft.count(game, 3));
        assertEquals(197_281L, Perft.count(game, 4));

        assertEquals(boardBefore, game.board().toString());
        assertEquals(Color.WHITE, game.sideToMove());
        assertTrue(game.history().isEmpty());
    }

    @Test
    @DisplayName("Kiwipete position perft depths 1 to 3")
    void kiwipete() {
        Game game = Fen.load(
                "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq -");
        String boardBefore = game.board().toString();

        assertEquals(48L, Perft.count(game, 1));
        assertEquals(2_039L, Perft.count(game, 2));
        assertEquals(97_862L, Perft.count(game, 3));

        assertEquals(boardBefore, game.board().toString());
        assertEquals(Color.WHITE, game.sideToMove());
        assertTrue(game.history().isEmpty());
    }

    @Test
    @DisplayName("endgame en-passant and pin position (position 3) perft depths 1 to 4")
    void positionThree() {
        Game game = Fen.load("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1");
        String boardBefore = game.board().toString();

        assertEquals(14L, Perft.count(game, 1));
        assertEquals(191L, Perft.count(game, 2));
        assertEquals(2_812L, Perft.count(game, 3));
        assertEquals(43_238L, Perft.count(game, 4));

        assertEquals(boardBefore, game.board().toString());
        assertEquals(Color.WHITE, game.sideToMove());
        assertTrue(game.history().isEmpty());
    }
}
