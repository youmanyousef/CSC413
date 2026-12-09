1. Where castling rights are kept, and how they change when a king or rook moves, or a rook is captured.

Castling rights and rules are stored in `Game`.  The castling rules are dictated by `Game`'s _history_. Everytime the Game asks for new legal moves, it "tries" to see if castling is possible. It checks the rook corners, or if the King has been moved from its square, and determines if castling is possible (along with making sure that the king cant get into check, etc.)

2. How the engine knows en passant is possible on this move.

It knows if en passant is possible by checking if the very last move in _history_ shows up as a pawn moving forward two spots, AND there is a pawn right next to it. Both of these checks live in `Game`, and `Board` knows how to undo them. 

3. How a castle and an en passant capture are represented as a Move, and how undoLastMove puts everything back.

`Move` keeps track of this using an Enum called `Kind`. If the Move is anything other than en passant or castle, its catagorized as _NORMAL_. Board checks the `Move`'s type - if its en passant or castle, then it knows how to apply the move on the board, and it knows how to undo them. Undoing en passant restores the old piece, since it's stored in the `Move`, and undoing castle restores the King and Rook pieces on their original squares.