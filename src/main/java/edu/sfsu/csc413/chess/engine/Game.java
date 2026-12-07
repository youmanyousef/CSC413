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

    private final boolean[] whiteCastlingRights; // [kingside, queenside]
    private final boolean[] blackCastlingRights; // [kingside, queenside]
    private final Position initialEnPassant;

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
        this(board, sideToMove, new boolean[]{true, true}, new boolean[]{true, true}, null);
    }

    private Game(Board board, Color sideToMove,
                 boolean[] whiteCastlingRights, boolean[] blackCastlingRights,
                 Position initialEnPassant) {
        this.board = board;
        this.sideToMove = sideToMove;
        this.whiteCastlingRights = whiteCastlingRights;
        this.blackCastlingRights = blackCastlingRights;
        this.initialEnPassant = initialEnPassant;
    }

    /**
     * Builds a game from FEN (Forsyth-Edwards Notation), loading piece
     * placement, side to move, castling rights, and en passant target square.
     *
     * @throws IllegalArgumentException if the FEN is malformed
     */
    public static Game fromFen(String fen) {
        if (fen == null || fen.isBlank()) {
            throw new IllegalArgumentException("FEN is empty");
        }
        String[] fields = fen.trim().split("\\s+");
        Board board = BoardFactory.fromFen(fields[0]);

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

        return new Game(board, side, wCastle, bCastle, enPassant);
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
        addEnPassantMoves(moves);

        return moves;
    }

    private void addEnPassantMoves(List<Move> moves) {
        Position target = null;
        Position capturedPawnPos = null;
        Piece capturedPawn = null;

        if (history.isEmpty()) {
            if (initialEnPassant == null) {
                return;
            }
            int expectedTargetRank = (sideToMove == Color.WHITE) ? 5 : 2;
            if (initialEnPassant.rank() != expectedTargetRank || !board.isEmpty(initialEnPassant)) {
                return;
            }
            Position candidatePos = initialEnPassant.offsetOrNull(0, -sideToMove.pawnDirection());
            if (candidatePos == null) {
                return;
            }
            Piece candidatePiece = board.pieceAt(candidatePos);
            if (candidatePiece == null
                    || candidatePiece.type() != PieceType.PAWN
                    || candidatePiece.color() != sideToMove.opposite()) {
                return;
            }
            target = initialEnPassant;
            capturedPawnPos = candidatePos;
            capturedPawn = candidatePiece;
        } else {
            Move lastOpponentMove = history.getLast();
            Piece lastPiece = lastOpponentMove.moved();
            Position lastPiecePos = lastOpponentMove.to();
            int enPassantRank = (sideToMove == Color.WHITE) ? 4 : 3;
            if (sideToMove != lastPiece.color()
                    && lastPiece.type() == PieceType.PAWN
                    && lastPiecePos.rank() == enPassantRank
                    && Math.abs(lastOpponentMove.to().rank() - lastOpponentMove.from().rank()) == 2) {
                capturedPawnPos = lastPiecePos;
                capturedPawn = lastPiece;
                target = new Position(lastPiecePos.file(),
                        lastPiecePos.rank() + sideToMove.pawnDirection());
            }
        }

        if (target == null) {
            return;
        }

        for (Position from : board.positionsOf(sideToMove)) {
            Piece foundPiece = board.pieceAt(from);
            if (foundPiece.type() == PieceType.PAWN) {
                boolean take = capturedPawnPos.equals(from.offsetOrNull(-1, 0))
                        || capturedPawnPos.equals(from.offsetOrNull(1, 0));
                if (take) {
                    Move pawnCapEnPassant = Move.enPassant(from, target, foundPiece, capturedPawn);

                    board.apply(pawnCapEnPassant);
                    if (!MoveGenerator.isInCheck(board, sideToMove)) {
                        moves.add(pawnCapEnPassant);
                    }
                    board.undo(pawnCapEnPassant);
                }
            }
        }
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
        boolean[] rights = (sideToMove == Color.WHITE) ? whiteCastlingRights : blackCastlingRights;
        int sideIndex = kingside ? 0 : 1;
        if (!rights[sideIndex]) {
            return;
        }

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
