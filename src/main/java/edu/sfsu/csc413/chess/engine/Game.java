package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * One game of chess: the board, whose turn it is, and the moves played so far.
 *
 * <p>Everything outside the engine — the console view, the controller,
 * eventually an AI — talks to this class and to nothing behind it. The view
 * never applies a move to a {@link Board} directly. That single rule is what
 * will let us swap the console for a graphical UI later without changing a
 * line of the rules.
 *
 * <p>{@code Game} is built by composition: it <em>has</em> a board, a history,
 * and a side to move, and it owns all three. Nothing else holds them.
 */
public class Game {

    private final Board board;

    private final List<Move> history = new ArrayList<>();

    private Color sideToMove;

    /**
     * Starts a game from the standard opening position.
     */
    public Game() {
        this(BoardFactory.standard(), Color.WHITE);
    }

    /**
     * Starts a game from a given position — used by tests and FEN loading.
     */
    public Game(Board board, Color sideToMove) {
        this.board = board;
        this.sideToMove = sideToMove;
    }

    public Board board() {
        return board;
    }

    public Color sideToMove() {
        return sideToMove;
    }

    /**
     * The moves played so far, oldest first.
     *
     * <p>Returns a copy. The list {@code Game} keeps is private, and handing it
     * out would let any caller rewrite the game's past.
     */
    public List<Move> history() {
        return List.copyOf(history);
    }

    /**
     * Every move the side to move may play right now.
     *
     * <p>At M3 "legal" means the right colour and the right geometry: every
     * pseudo-legal move of every piece belonging to {@link #sideToMove()}. King
     * safety arrives in M5 and tightens this method without changing its name
     * or its callers.
     */
    public List<Move> legalMoves() {
        List<Move> moves = MoveGenerator.legalMoves(board, sideToMove);

        addCastlingMoves(moves);

        /* en passant rules here */
        if (history.isEmpty()) {
            return moves;
        }
        Move lastOpponentMove =  history.getLast();
        Piece lastPiece = lastOpponentMove.moved();
        Position lastPiecePos = lastOpponentMove.to();
        int enPassantRank = sideToMove == Color.WHITE ? 4 : 3;
        if (sideToMove != lastPiece.color()
                && lastPiece.type() == PieceType.PAWN
                && lastPiecePos.rank() == enPassantRank
                && Math.abs(lastOpponentMove.to().rank() - lastOpponentMove.from().rank()) == 2) {
            //List<Move> pawnMoves = new ArrayList<>();
            for (Position from : board.positionsOf(sideToMove)) {
                Piece foundPiece = board.pieceAt(from);

                if (foundPiece.type() == PieceType.PAWN) {

                    //pawnMoves.addAll(foundPiece.pseudoLegalMoves(board, from));
                    boolean take = lastPiecePos.equals(from.offsetOrNull(-1, 0)) ||
                            lastPiecePos.equals(from.offsetOrNull(1, 0));
                    if (take) {
                        Position target = new Position(lastPiecePos.file(),
                                lastPiecePos.rank() + sideToMove.pawnDirection());
                        Move pawnCapEnPassant = Move.enPassant(from, target, foundPiece, lastPiece);

                        board.apply(pawnCapEnPassant);
                        if (!MoveGenerator.isInCheck(board, sideToMove)) {
                            moves.add(pawnCapEnPassant);
                        }
                        board.undo(pawnCapEnPassant);
                    }

                }

            }
        }


        return moves;
    }

    private void addCastlingMoves(List<Move> moves) {
        int homeRank = (sideToMove == Color.WHITE) ? 0 : 7;
        Position kingHome = new Position(4, homeRank);
        Piece king = board.pieceAt(kingHome);

        if (king == null || king.type() != PieceType.KING || king.color() != sideToMove) {
            return;
        }
        if (hasMovedFrom(kingHome) || MoveGenerator.isInCheck(board, sideToMove)) {
            return;
        }

        tryAddCastle(moves, king, kingHome, homeRank, true);
        tryAddCastle(moves, king, kingHome, homeRank, false);
    }

    private void tryAddCastle(List<Move> moves, Piece king, Position kingHome,
                              int homeRank, boolean kingside) {
        int rookFile = kingside ? 7 : 0;
        int kingToFile = kingside ? 6 : 2;
        int step = kingside ? 1 : -1;

        Position rookHome = new Position(rookFile, homeRank);
        Piece rook = board.pieceAt(rookHome);
        if (rook == null || rook.type() != PieceType.ROOK || rook.color() != sideToMove) {
            return;
        }
        if (hasMovedFrom(rookHome) || hasBeenCapturedAt(rookHome)) {
            return;
        }

        for (int f = 4 + step; f != rookFile; f += step) {
            if (!board.isEmpty(new Position(f, homeRank))) {
                return;
            }
        }

        Color opponent = sideToMove.opposite();
        Position transit = new Position(4 + step, homeRank);
        Position destination = new Position(kingToFile, homeRank);
        if (MoveGenerator.isAttacked(board, transit, opponent)
                || MoveGenerator.isAttacked(board, destination, opponent)) {
            return;
        }

        moves.add(Move.castle(kingHome, destination, king));
    }

    private boolean hasMovedFrom(Position square) {
        return history.stream().anyMatch(m -> m.from().equals(square));
    }

    private boolean hasBeenCapturedAt(Position square) {
        return history.stream().anyMatch(m -> m.to().equals(square));
    }

    /**
     * Finds the legal move matching notation such as {@code "e2e4"} or
     * {@code "e7e8q"}, if there is one.
     *
     * <p>Returning an {@link Optional} rather than null or an exception says
     * plainly that "no such move" is an ordinary outcome here — the player
     * simply typed something they cannot play — and it makes the caller deal
     * with that case.
     */
    public Optional<Move> findLegalMove(String notation) {
        try {
            for (Move move : legalMoves()) {
                if (move.toString().equals(notation)) {
                    return Optional.of(move);
                }
            }
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
        return Optional.empty();
    }

    /**
     * Plays a move and passes the turn.
     *
     * @throws IllegalArgumentException if the move is not currently legal —
     *         a programming error, since callers should choose from
     *         {@link #legalMoves()}
     */
    public void play(Move move) {
        if (!legalMoves().contains(move)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }
        board.apply(move);
        history.add(move);
        sideToMove = sideToMove.opposite();
    }

    /**
     * Takes back the most recent move, returning it if there was one.
     *
     * <p>Undo costs us almost nothing because {@link Move} already records what
     * was captured. In Week 10 this becomes the Command pattern proper.
     */
    public Optional<Move> undoLastMove() {
        if (history.isEmpty()) {
            return Optional.empty();
        }
        Move move = history.removeLast();
        board.undo(move);
        sideToMove = sideToMove.opposite();
        return Optional.of(move);
    }

    /** Returns the state of the game, GameStatus type */
    public GameStatus status() {
        //throw new UnsupportedOperationException("M6: to be implemented");
        return MoveGenerator.status(board, sideToMove);
    }

    /** Returns true if the game is over */
    public boolean isGameOver() {
        //throw new UnsupportedOperationException("M6: to be implemented");
        return status().isGameOver();
    }
}
