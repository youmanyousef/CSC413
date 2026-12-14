package edu.sfsu.csc413.chess.model;

/**
 * A single move: which piece went where, and what happened as a result.
 *
 * <p>A move records enough information to be <em>undone</em>. That is why
 * {@code captured} is stored here rather than being recomputed later — once the
 * move has been applied, the board no longer knows what used to stand on the
 * destination square. In Week 10 this record becomes the payload of the Command
 * pattern, and {@code captured} is exactly what makes {@code undo()} possible.
 *
 * <p>Fields other than {@code from}, {@code to}, and {@code moved} are optional:
 * {@code captured} and {@code promotesTo} are {@code null} when they do not
 * apply. Use the static factory methods below rather than the canonical
 * constructor; they read better at the call site and document intent.
 *
 * @param from        the square the piece left
 * @param to          the square the piece arrived on
 * @param moved       the piece that moved
 * @param captured    the piece removed by this move, or null for a quiet move
 * @param promotesTo  the type a pawn became, or null if this is not a promotion
 */
public record Move(Position from, Position to, Piece moved, Piece captured, PieceType promotesTo, Kind kind) {

    public enum Kind { NORMAL, EN_PASSANT, CASTLE, DUCK_MOVE}

    /**
     * Make sure old Move calls are still supported
     */
    public Move(Position from, Position to, Piece moved, Piece captured, PieceType promotesTo) {
        this(from, to, moved, captured, promotesTo, Kind.NORMAL);
    }

    /**
     * Pawn captured with en passant
     */
    public static Move enPassant(Position from, Position to, Piece moved, Piece captured) {
        return new Move(from, to, moved, captured, null, Kind.EN_PASSANT);
    }

    /**
     * King castling with Rook
     */
    public static Move castle(Position from, Position to, Piece king) {
        return new Move(from, to, king, null, null, Kind.CASTLE);
    }

    /**
     * Duck Moves
     */
    public static Move duck(Position from, Position to) {
        return new Move(from, to, (new Duck()), null, null, Kind.DUCK_MOVE);
    }

    public boolean isEnPassant() {
        return kind == Kind.EN_PASSANT;
    }

    public boolean isCastle() {
        return kind == Kind.CASTLE;
    }

    public boolean isDuckMove() {
        return kind == Kind.DUCK_MOVE;
    }

    /**
     * A move to an empty square.
     */
    public static Move quiet(Position from, Position to, Piece moved) {
        //throw new UnsupportedOperationException("M2: implement Move.quiet");
        return new Move(from, to, moved, null, null);
    }

    /**
     * A move that removes an enemy piece from the destination square.
     */
    public static Move capture(Position from, Position to, Piece moved, Piece captured) {
        //throw new UnsupportedOperationException("M2: implement Move.capture");
        return new Move(from, to, moved, captured, null);
    }

    /**
     * A pawn reaching the far rank and becoming {@code promotesTo}.
     */
    public static Move promotion(Position from, Position to, Piece moved, Piece captured, PieceType promotesTo) {
        //throw new UnsupportedOperationException("M2: implement Move.promotion");
        return new Move(from, to, moved, captured, promotesTo);
    }
    private boolean isNotValidMove(Position f, Position t) {
        return !Position.isOnBoard(to.file(), to.rank()) || !Position.isOnBoard(from.file(), from.rank()); // is it supposed to be and, or?
    }
    public boolean isCapture() {
        if (isNotValidMove(from, to)) {
            return false;
        }
        return captured != null;
    }

    public boolean isPromotion() {
        if (isNotValidMove(from, to)) {
            return false;
        }
        return (to.rank() == 0 || to.rank() == (Position.BOARD_SIZE - 1)) && promotesTo != null;
    }

    /**
     * This move in the long algebraic notation the console UI reads and writes,
     * e.g. {@code "e2e4"} or {@code "e7e8q"} for a promotion.
     */
    @Override
    public String toString() {
        //throw new UnsupportedOperationException("M2: implement Move.toString");
        StringBuilder text = new StringBuilder();
        // Piece piece = board.pieceAt(from);
        if (this.kind == Kind.DUCK_MOVE) {
            return to.toString();
        }
        text.append(from);
        /*if (isCapture()) {
            text.append('x');
        }*/ // is this not correct FEN?
        text.append(to);
        if (promotesTo != null) { // isPromotion() does weird bug? figure out why: GameTest.startFromFen:121 » NullPointer
            //System.out.println(isPromotion() + " - "+promotesTo);

            char sym = promotesTo.symbol();

            if (moved.color() == Color.WHITE) {
                text.append(Character.toLowerCase(sym)); // this doesn't make sense to me why this works
            } else {
                text.append(Character.toUpperCase(sym));
            }
        }
        /*
        if (isPromotion()) {
            // this is not the way to do this

            if (!Character.isLowerCase(moved.symbol())) {
                text.append(String.valueOf(promotesTo.symbol()).toLowerCase());
            } else {
                text.append(promotesTo.symbol());
            }
        }*/
        return text.toString();
    }
}