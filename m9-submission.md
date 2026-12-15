# M8 Submission:

## Group:

Benji Kallen (bkallencf) - configured DuckGame

Joseph Altareb (youmanyousef)

Radin Gumban (raiden1349)

## What We Built:

We are building a new chess variant called Duck Chess, where we introduce a new
piece called the Duck that is moved after each player move. It can be placed
on any empty square on the board, and is an immovable object. No other piece can
go through it nor it can be captured. Our base goal is to be able to show the 
duck in a view on the board, and can be moved after each player move. This
variant can be activated at first by typing in 'duck' to the console for the
first prompted.

For the stretch goal, since the Duck acts as a blocker, every piece should not be
able to go through it and in this variant, there is no check mate (the winning
objective is to capture the king), and castling rules will be relaxed in this case.
We were able to handily achieve this part.

## The Check:

We have seven tests that we have created to account for this new change.
They are located in MoveGeneratorTest.java. These tests are:

**cannotTakeDuckPiece:** Shows that the duck piece is not able to be captured.

**undoingBringsDuckOffBoardAtStart():** When the first move in a game is undone,
the duck piece is taken off the board. (At the beginning, the duck is not shown
until it is placed on the board after the first move by white.)

**undoingDuckToLastLocation():** In any other move, when a move is being undone, 
the duck piece is sent to the last position before the move.

**takingKingEndsTheGame():** Shows that if the king is captured during any move,
it ends the game in checkmate.

There are also some in SpecialMovesTest.java. These are:

**duckChessCanCastleOutOfCheck** When the king is attacked, it can still castle,
unlike in normal chess.

**duckChessCanCastleThroughCheck** If the squares between the king and rook are
under attack, the king can still castle through them.

**duckChessCanCastleIntoCheck** Castling can result in the king being attacked by
a piece.

## What Doesn't Work:

## Member Logs ##

### Benji ###
1. No tools were used.

2. This project required removing checks and stalemates which meant recreating Game 
into DuckGame and changing MoveGenerator, especially status. The duck itself also
had to be moved in between turns and couldn't be taken which required changing Piece, 
Pawn, and reconfiguring just about every instance of pseudoLegalMoves across the
entire project (Game, MoveGenerator, Piece). Finally, undo became weird because the
Duck has no origin at first and must be evaporated into the ether upon an undo.

3. N/A

4. undoLastMove() in DuckGame calls upon undoLastMove() from Game, which relies on 
Board's undo(). This had to be reconfigured to ensure that the from square exists,
or else do nothing with it and essentially delete the object off the board.
legalMoves() in DuckGame was changed such that it actually relies on
pseudoLegalMoves() from MoveGenerator to remove checking for checks. This, in
addition to Color checks (now including the DUCK Color), allows DuckGame.play() to 
search for the moves and switch the color based on the move done 2 moves ago.