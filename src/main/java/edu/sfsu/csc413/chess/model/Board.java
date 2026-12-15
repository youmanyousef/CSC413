package edu.sfsu.csc413.chess.model;

import edu.sfsu.csc413.chess.factory.PieceFactory;

import java.util.List;
import java.util.ArrayList;

public class Board {
    private final Piece[][] squares = new Piece[Position.BOARD_SIZE][Position.BOARD_SIZE];

    public Board() {

    }

    private void checkOnBoard(Position position) {
        int file = position.file();
        int rank = position.rank();
        if (!Position.isOnBoard(file, rank)) {
            throw new IllegalArgumentException("Not a valid position on the board.");
        }
    }

    public Piece pieceAt(Position position) {
        checkOnBoard(position);
        int file = position.file();
        int rank = position.rank();
        return squares[file][rank];

    }

    public boolean isEmpty(Position position) {
        if (pieceAt(position) == null) {
            return true;
        }
        return false;
    }

    public void place(Position position, Piece piece) {
        //assuming that place() can also replace existing pieces
        checkOnBoard(position);
        int file = position.file();
        int rank = position.rank();
        squares[file][rank] = piece;
    }

    public List<Position> positionsOf(Color color) {
        List<Position> tempList = new ArrayList<Position>();
        for (int f = 0; f < Position.BOARD_SIZE; f++) {
            for (int r = 0; r < Position.BOARD_SIZE; r++) {
                Piece tempPiece = squares[f][r];
                if (tempPiece == null) { continue; } 
                if (tempPiece.color() == color) {
                    tempList.add(new Position(f, r));
                }
            }
        }
        return tempList;
    }

    /**
     *
     * I've chosen to use PieceFactory to save time from writing a new switch statement.
     * This handle's all the promotion cases from pawn to other PieceTypes
     */
    public void apply(Move move) {   // lift the piece off `from`, set it down on `to`
        int from_f = -1;
        int from_r = -1;
        int to_f = -1;
        int to_r = -1;
        Piece fromPiece = null;
        if (move.from() != null) {
            from_f = move.from().file();
            from_r = move.from().rank();
            fromPiece = squares[from_f][from_r];
        }
        if (move.to() != null) {
            to_f = move.to().file();
            to_r = move.to().rank();
        }
        if (fromPiece != null) {
            if (move.isPromotion()) {
                squares[to_f][to_r] = PieceFactory.create(move.promotesTo(), fromPiece.color());
            } else {
                squares[to_f][to_r] = fromPiece;
            }
            squares[from_f][from_r] = null;
        } else if (move.isDuckMove()) {
            squares[to_f][to_r] = new Duck();
        }

        if (move.isEnPassant()) {
            squares[to_f][from_r] = null;
        } else if (move.isCastle()) {
            boolean kingside = to_f > from_f;
            int rookFromFile = kingside ? 7 : 0;
            int rookToFile = kingside ? 5 : 3;
            squares[rookToFile][from_r] = squares[rookFromFile][from_r];
            squares[rookFromFile][from_r] = null;
        }
    }

    public void undo(Move move) {     // put `moved` back on `from`; put `captured` (or null) back on `to`
        int from_f = -1;
        int from_r = -1;
        int to_f = -1;
        int to_r = -1;

        if (move.from() != null) {
            from_f = move.from().file();
            from_r = move.from().rank();
            squares[from_f][from_r] = move.moved();
        }
        if (move.to() != null) {
            to_f = move.to().file();
            to_r = move.to().rank();
        }
        if (move.isEnPassant()) {
            squares[to_f][to_r] = null;
            squares[to_f][from_r] = move.captured();
        } else {
            squares[to_f][to_r] = move.captured();
            if (move.isCastle()) {
                boolean kingside = to_f > from_f;
                int rookFromFile = kingside ? 7 : 0;
                int rookToFile = kingside ? 5 : 3;
                squares[rookFromFile][from_r] = squares[rookToFile][from_r];
                squares[rookToFile][from_r] = null;
            }
        }
    }

    public Position kingPosition(Color color) {
        // throw new UnsupportedOperationException("M5: to be implemented");
        List<Position> piecesOfThisColor = positionsOf(color);
        for (Position pos : piecesOfThisColor) {
            Piece currentPiece = pieceAt(pos);
            if (currentPiece.type() == PieceType.KING) {
                return pos;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder();
        for (int rank = Position.BOARD_SIZE - 1; rank >= 0; rank--) {  // rank 8 first
            // ... this rank's squares, file a to h: a letter per piece,
            //     a digit for each run of empties
            int currentEmptySquares = 0;
            for (int f = 0; f < Position.BOARD_SIZE; f++) {
                Position currentSquarePosition = new Position(f, rank);
                if (isEmpty(currentSquarePosition)) {
                    currentEmptySquares ++;
                } else {
                    
                    if (currentEmptySquares > 0) {
                        text.append(currentEmptySquares);
                        currentEmptySquares = 0;
                    }
                    text.append(squares[f][rank].symbol());
                }
            }

            if (currentEmptySquares > 0) {
                text.append(currentEmptySquares);
            }

            if (rank > 0) {
                text.append('/');
            }
        }
        return text.toString();
    }    

}
