package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;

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

        //addCastlingMoves
        //addEnPassantMoves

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
}
