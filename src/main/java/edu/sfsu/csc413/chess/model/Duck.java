package edu.sfsu.csc413.chess.model;

import java.util.ArrayList;
import java.util.List;

/**
 * The duck: A special piece only used in Duck Chess, a variant of chess
 *
 * <p>This type of piece is only moved after a player plays their piece onto the board.
 * It can move to ANY empty space on the board, and acts as a barrier to any other piece.
 * No piece can go through it nor it can land on that square as well. Knights would still
 * be able to jump over the duck as normal.
 */
public class Duck extends Piece {


    public Duck() {
        super(Color.DUCK, PieceType.DUCK);
    }

    @Override
    public List<Move> pseudoLegalMoves(Board board, Position from) {
        List<Move> moves = new ArrayList<>();
        for (int i = 0; i < Position.BOARD_SIZE; i++){
            for (int j = 0; j < Position.BOARD_SIZE; j++){
                if (board.pieceAt(new Position(i,j)) == null){
                    moves.add(Move.duck(from, new Position(i,j)));
                }
            }
        }
        return moves;
        //throw new UnsupportedOperationException("M2: implement King.pseudoLegalMoves");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        return o instanceof Duck;
    }
}
