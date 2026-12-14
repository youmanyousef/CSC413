package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Duck;

import java.util.List;

public class DuckGame extends Game {
    
    public DuckGame() {
       super();
    }

    public DuckGame(Board board, Color sideToMove) {
        super(board, sideToMove);
    }

    public DuckGame(Board board, Color sideToMove,
         boolean[] whiteCastlingRights, boolean[] blackCastlingRights,
         Position initialEnPassant) {
        super(board, sideToMove, whiteCastlingRights, blackCastlingRights, initialEnPassant);
    }

    @Override
    public List<Move> legalMoves() {
        List<Move> moves = MoveGenerator.pseudoLegalMoves(this.board(), this.sideToMove());

        // Ensures the current side is either black or white because there are no en passant or castling moves for duck
        if (this.sideToMove() != Color.DUCK) {
            addCastlingMoves(moves);
            addEnPassantMoves(moves);
        }

        // Duck is not initially on the board
        if (this.sideToMove() == Color.DUCK && this.history().size() <= 1) {
            Duck tempDuck = new Duck();
            moves.addAll(tempDuck.pseudoLegalMoves(this.board(), null));
        }

        return moves;
    }

    // Will never be reached when Color == DUCK
    private void addEnPassantMoves(List<Move> moves) {
        Position target = null;
        Position capturedPawnPos = null;
        Piece capturedPawn = null;

        if (this.history().isEmpty()) {
            if (this.initialEnPassant() == null) {
                return;
            }
            int expectedTargetRank = (this.sideToMove() == Color.WHITE) ? 5 : 2;
            if (this.initialEnPassant().rank() != expectedTargetRank || !this.board().isEmpty(this.initialEnPassant())) {
                return;
            }
            Position candidatePos = this.initialEnPassant().offsetOrNull(0, -this.sideToMove().pawnDirection());
            if (candidatePos == null) {
                return;
            }
            Piece candidatePiece = this.board().pieceAt(candidatePos);
            if (candidatePiece == null
                    || candidatePiece.type() != PieceType.PAWN
                    || candidatePiece.color() != this.sideToMove().opposite()) {
                return;
            }
            target = this.initialEnPassant();
            capturedPawnPos = candidatePos;
            capturedPawn = candidatePiece;
        } else {
            Move lastOpponentMove = this.history().getLast();
            Piece lastPiece = lastOpponentMove.moved();
            Position lastPiecePos = lastOpponentMove.to();
            int enPassantRank = (this.sideToMove() == Color.WHITE) ? 4 : 3;
            if (this.sideToMove() != lastPiece.color()
                    && lastPiece.type() == PieceType.PAWN
                    && lastPiecePos.rank() == enPassantRank
                    && Math.abs(lastOpponentMove.to().rank() - lastOpponentMove.from().rank()) == 2) {
                capturedPawnPos = lastPiecePos;
                capturedPawn = lastPiece;
                target = new Position(lastPiecePos.file(),
                        lastPiecePos.rank() + this.sideToMove().pawnDirection());
            }
        }

        if (target == null) {
            return;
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

    public void play(Move move) {
        if (!legalMoves().contains(move)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }
        this.board().apply(move);
        this.addHistory(move);
        if (this.sideToMove() == Color.DUCK) {
            this.changeSideToMove(this.history().getLast().moved().color());
        }
    }
}
