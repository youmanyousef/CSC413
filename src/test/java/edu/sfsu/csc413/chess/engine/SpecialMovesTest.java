/** This test was created with the help of AI. */
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for chess rules that depend on move history and king safety:
 * en passant and castling.
 */
class SpecialMovesTest {

    private void play(Game game, String... notations) {
        for (String notation : notations) {
            Move move = game.findLegalMove(notation).orElseThrow(
                    () -> new AssertionError("Expected " + notation + " to be legal"));
            game.play(move);
        }
    }

    // ------------------------------------------------------------------
    // En passant
    // ------------------------------------------------------------------

    @Test
    @DisplayName("en passant is legal right after an adjacent two-square pawn advance")
    void enPassantCapturesPassingPawn() {
        // Black pawn on d7, white pawn on e5.
        Game game = new Game(BoardFactory.fromFen("4k3/3p4/8/4P3/8/8/8/4K3"), Color.BLACK);
        play(game, "d7d5", "e5d6");

        assertTrue(game.board().isEmpty(Position.parse("e5")));
        assertTrue(game.board().isEmpty(Position.parse("d5")),
                "captured pawn on d5 should be removed");
        assertEquals(PieceType.PAWN, game.board().pieceAt(Position.parse("d6")).type());
        assertEquals(Color.WHITE, game.board().pieceAt(Position.parse("d6")).color());
    }

    @Test
    @DisplayName("undoing en passant restores both the capturing and captured pawns")
    void undoRestoresEnPassant() {
        Game game = new Game(BoardFactory.fromFen("4k3/3p4/8/4P3/8/8/8/4K3"), Color.BLACK);
        play(game, "d7d5", "e5d6");

        game.undoLastMove();

        assertEquals(Color.WHITE, game.board().pieceAt(Position.parse("e5")).color());
        assertEquals(Color.BLACK, game.board().pieceAt(Position.parse("d5")).color());
        assertTrue(game.board().isEmpty(Position.parse("d6")));
    }

    @Test
    @DisplayName("en passant expires if not played on the very next move")
    void enPassantExpiresAfterOneTurn() {
        Game game = new Game(BoardFactory.fromFen("4k3/p2p4/8/4P3/8/8/P7/4K3"), Color.BLACK);
        play(game, "d7d5", "a2a3", "a7a6");

        assertTrue(game.findLegalMove("e5d6").isEmpty(),
                "en passant is only available immediately after the two-square push");
    }

    @Test
    @DisplayName("en passant is not allowed when the enemy pawn reached the square in single steps")
    void enPassantRequiresTwoSquareAdvance() {
        Game game = new Game(BoardFactory.fromFen("4k3/3p4/8/4P3/8/8/P7/4K3"), Color.BLACK);
        play(game, "d7d6", "a2a3", "d6d5");

        assertTrue(game.findLegalMove("e5d6").isEmpty());
    }

    @Test
    @DisplayName("en passant is illegal if removing both pawns exposes the king to check")
    void enPassantCannotExposeKingOnRank() {
        // White king on a5, white pawn on e5, black rook on h5.
        // After d7d5, capturing en passant removes both d5 and e5, exposing a5 to h5.
        Game game = new Game(BoardFactory.fromFen("4k3/3p4/8/K3P2r/8/8/8/8"), Color.BLACK);
        play(game, "d7d5");

        assertTrue(game.findLegalMove("e5d6").isEmpty());
    }

    // ------------------------------------------------------------------
    // Castling
    // ------------------------------------------------------------------

    @Test
    @DisplayName("kingside castling moves both the king and the h-rook")
    void kingsideCastlingMovesKingAndRook() {
        Game game = new Game(BoardFactory.fromFen("4k3/8/8/8/8/8/8/R3K2R"), Color.WHITE);
        play(game, "e1g1");

        assertEquals(PieceType.KING, game.board().pieceAt(Position.parse("g1")).type());
        assertEquals(PieceType.ROOK, game.board().pieceAt(Position.parse("f1")).type());
        assertTrue(game.board().isEmpty(Position.parse("e1")));
        assertTrue(game.board().isEmpty(Position.parse("h1")));
    }

    @Test
    @DisplayName("queenside castling moves both the king and the a-rook")
    void queensideCastlingMovesKingAndRook() {
        Game game = new Game(BoardFactory.fromFen("4k3/8/8/8/8/8/8/R3K2R"), Color.WHITE);
        play(game, "e1c1");

        assertEquals(PieceType.KING, game.board().pieceAt(Position.parse("c1")).type());
        assertEquals(PieceType.ROOK, game.board().pieceAt(Position.parse("d1")).type());
        assertTrue(game.board().isEmpty(Position.parse("e1")));
        assertTrue(game.board().isEmpty(Position.parse("a1")));
        assertTrue(game.board().isEmpty(Position.parse("b1")));
    }

    @Test
    @DisplayName("undoing castling returns both the king and the rook")
    void undoRestoresCastling() {
        Game game = new Game(BoardFactory.fromFen("4k3/8/8/8/8/8/8/R3K2R"), Color.WHITE);
        play(game, "e1g1");

        game.undoLastMove();

        assertEquals(PieceType.KING, game.board().pieceAt(Position.parse("e1")).type());
        assertEquals(PieceType.ROOK, game.board().pieceAt(Position.parse("h1")).type());
        assertTrue(game.board().isEmpty(Position.parse("g1")));
        assertTrue(game.board().isEmpty(Position.parse("f1")));
    }

    @Test
    @DisplayName("cannot castle when any square between the king and rook is occupied")
    void castlingBlockedByPieces() {
        // b1 knight blocks queenside, f1 bishop blocks kingside.
        Game game = new Game(BoardFactory.fromFen("4k3/8/8/8/8/8/8/RN2KB1R"), Color.WHITE);

        assertTrue(game.findLegalMove("e1g1").isEmpty());
        assertTrue(game.findLegalMove("e1c1").isEmpty());
    }

    @Test
    @DisplayName("cannot castle after the king has moved, even if it returns to e1")
    void cannotCastleAfterKingMoved() {
        Game game = new Game(BoardFactory.fromFen("4k3/8/8/8/8/8/8/R3K2R"), Color.WHITE);
        play(game, "e1e2", "e8e7", "e2e1", "e7e8");

        assertTrue(game.findLegalMove("e1g1").isEmpty());
        assertTrue(game.findLegalMove("e1c1").isEmpty());
    }

    @Test
    @DisplayName("moving one rook revokes castling only on that side")
    void movingRookRevokesOnlyThatSide() {
        Game game = new Game(BoardFactory.fromFen("4k3/8/8/8/8/8/8/R3K2R"), Color.WHITE);
        play(game, "h1g1", "e8d8", "g1h1", "d8e8");

        assertTrue(game.findLegalMove("e1g1").isEmpty(), "kingside rook already moved");
        assertTrue(game.findLegalMove("e1c1").isPresent(), "queenside rook has not moved");
    }

    @Test
    @DisplayName("cannot castle out of check")
    void cannotCastleOutOfCheck() {
        Game game = new Game(BoardFactory.fromFen("4r2k/8/8/8/8/8/8/R3K2R"), Color.WHITE);

        assertTrue(game.findLegalMove("e1g1").isEmpty());
        assertTrue(game.findLegalMove("e1c1").isEmpty());
    }

    @Test
    @DisplayName("cannot castle through an attacked square")
    void cannotCastleThroughCheck() {
        // Black rook on f8 attacks f1, blocking kingside castling only.
        Game game = new Game(BoardFactory.fromFen("5r1k/8/8/8/8/8/8/R3K2R"), Color.WHITE);

        assertTrue(game.findLegalMove("e1g1").isEmpty());
        assertTrue(game.findLegalMove("e1c1").isPresent());
    }

    @Test
    @DisplayName("cannot castle into check")
    void cannotCastleIntoCheck() {
        // Black rook on g8 attacks g1, blocking kingside castling only.
        Game game = new Game(BoardFactory.fromFen("6rk/8/8/8/8/8/8/R3K2R"), Color.WHITE);

        assertTrue(game.findLegalMove("e1g1").isEmpty());
        assertTrue(game.findLegalMove("e1c1").isPresent());
    }

    @Test
    @DisplayName("queenside castling is allowed when b1 is attacked")
    void queensideCastlingAllowedWhenB1Attacked() {
        // Black rook on b8 attacks b1; only the rook passes through b1, not the king.
        Game game = new Game(BoardFactory.fromFen("1r2k3/8/8/8/8/8/8/R3K2R"), Color.WHITE);

        assertTrue(game.findLegalMove("e1c1").isPresent());
    }

    @Test
    @DisplayName("in duck chess, you can castle out of check")
    void duckChessCanCastleOutOfCheck() {
        DuckGame game = new DuckGame(BoardFactory.fromFen("4r2k/8/8/8/8/8/8/R3K2R"), Color.WHITE);

        assertFalse(game.findLegalMove("e1g1").isEmpty());
        assertFalse(game.findLegalMove("e1c1").isEmpty());
    }

    @Test
    @DisplayName("in duck chess, you can castle through an attacked square")
    void duckChessCanCastleThroughCheck() {
        // Black rook on f8 attacks f1, blocking kingside castling only.
        DuckGame game = new DuckGame(BoardFactory.fromFen("5r1k/8/8/8/8/8/8/R3K2R"), Color.WHITE);

        assertFalse(game.findLegalMove("e1g1").isEmpty());
        assertFalse(game.findLegalMove("e1c1").isPresent());
    }

    @Test
    @DisplayName("in duck chess, you can castle into check")
    void duckChessCanCastleIntoCheck() {
        // Black rook on g8 attacks g1, blocking kingside castling only.
        DuckGame game = new DuckGame(BoardFactory.fromFen("6rk/8/8/8/8/8/8/R3K2R"), Color.WHITE);

        assertFalse(game.findLegalMove("e1g1").isEmpty());
        assertFalse(game.findLegalMove("e1c1").isPresent());
    }
}
