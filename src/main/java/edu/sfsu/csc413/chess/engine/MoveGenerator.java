package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates the moves a side may play in a given position.
 *
 * <p>This class exists because of a question no single piece can answer. A
 * piece knows how it moves; it does not know the rule that applies to every
 * piece at once: <strong>you may not leave your own king attacked.</strong>
 * That rule needs the whole board, and it arrives in M5. This week the class
 * is where the generation loop lives, moved out of {@code Game}, so that when
 * the rule arrives it has a home.
 *
 * <p>Notice what this class is not. It holds no state: no board, no side to
 * move, no history. Everything it needs arrives as a parameter, so its methods
 * are {@code static} and it cannot be instantiated. Ask it the same question
 * about the same board twice and you get the same answer.
 *
 * <p>Nothing outside the {@code engine} package needs this class. The view and
 * {@code Main} talk to {@link Game}, which decides what "legal" means. That is
 * why one of the two methods below has no access modifier.
 */
public final class MoveGenerator {



    private MoveGenerator() {
    }

    /**
     * Every move {@code color} may legally play in the given position.
     *
     * <p>At M4 this is {@link #pseudoLegalMoves} unfiltered: the right colour
     * and the right geometry. M5 adds the one global rule, king safety, here
     * and only here. {@code Game.legalMoves()} calls this and does not change
     * when it tightens.
     */
    public static List<Move> legalMoves(Board board, Color color) {
        //return pseudoLegalMoves(board, color);
        List<Move> moves = new ArrayList<>();
        for (Move move : pseudoLegalMoves(board, color)) {
            if (move == null) {continue;}
            board.apply(move);
            if (!MoveGenerator.isInCheck(board, color)) {
                moves.add(move);
            }
            board.undo(move);
        }
        return moves;
    }

    /**
     * Every geometrically possible move for {@code color}, king safety aside.
     *
     * <p>This is the loop from session 6 §3 and M3's {@code Game.legalMoves()},
     * moved here unchanged. Note how little it knows: it never asks what kind
     * of piece it is looking at. It asks each piece for its own moves.
     *
     * <p>Package-private on purpose. Only {@code Game} and this class's tests,
     * both in {@code engine}, may call it. A view that wants the moves asks
     * {@code Game}.
     */
    static List<Move> pseudoLegalMoves(Board board, Color color) {
        //throw new UnsupportedOperationException("M4: implement MoveGenerator.pseudoLegalMoves");
        List<Move> moves = new ArrayList<>();
        for (Position from : board.positionsOf(color)) {
            moves.addAll(board.pieceAt(from).pseudoLegalMoves(board, from));
        }
        return moves;
    }

    /**
     * true if color's king is attacked by the other color
     */
    public static boolean isInCheck(Board board, Color color) {
        //throw new UnsupportedOperationException("M5: to be implemented");
        Position kingPosition = board.kingPosition(color);
        if (kingPosition == null) {return false;}
        return isAttacked(board, kingPosition, color.opposite());
    }

    /**
     * true if any piece of color attacker attacks target
     */
    public static boolean isAttacked(Board board, Position target, Color attacker) {
        //throw new UnsupportedOperationException("M5: to be implemented");
        if (target == null) {return false;}
        for (Position pos : board.positionsOf(attacker)) {
            Piece attackerPiece = board.pieceAt(pos);
            if (attackerPiece.attacks(board, pos, target)) {
                return true;
            }
        }
        return false;
    }

    /** returns a GameStatus type when given a board and side to move
     * */
    public static GameStatus status(Board board, Color sideToMove, boolean isDuckChess) {
        List<Move> legalMoves;
        if (!isDuckChess) {
            legalMoves = legalMoves(board, sideToMove);
            if (isInCheck(board, sideToMove)) {
                if (legalMoves.isEmpty()) {
                    return GameStatus.CHECKMATE;
                } else {
                    return GameStatus.CHECK;
                }
            }
        } else {
            legalMoves = pseudoLegalMoves(board, sideToMove);
            boolean duckExists = false;
            boolean whiteKingExists = false;
            boolean blackKingExists = false;
            for (int i = 0; i < Position.BOARD_SIZE; i++) {
                for (int j = 0; j < Position.BOARD_SIZE; j++) {
                    Piece piece = board.pieceAt(new Position(i,j));
                    if (piece == null) {
                        continue;
                    }
                    if (piece.type() == PieceType.DUCK) {
                        duckExists = true;
                    }
                    if (piece.type() == PieceType.KING) {
                        if (piece.color() == Color.WHITE) {
                            whiteKingExists = true;
                        } else {
                            blackKingExists = true;
                        }
                    }
                }
            }
            if (!(whiteKingExists && blackKingExists)) {
                return GameStatus.CHECKMATE;
            }
            if (sideToMove == Color.DUCK && !duckExists) {
                legalMoves.addAll(new Duck().pseudoLegalMoves(board, null));
            }
        }
        if (legalMoves.isEmpty()) {
            return GameStatus.STALEMATE;
        } else {
            return GameStatus.IN_PROGRESS;
        }
        //throw new UnsupportedOperationException("M6: to be implemented");
    }

    public static GameStatus status(Board board, Color sideToMove) {
        return status(board, sideToMove, false);
        //throw new UnsupportedOperationException("M6: to be implemented");
    }
}
