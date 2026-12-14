# M8 Submission:

## Group:

Benji Kallen (bkallencf)

Joseph Altareb (youmanyousef)

Radin Gumban (raiden1349)

## What We Built:

We are building a new chess variant called Duck Chess, where we introduce a new
piece called the Duck that is moved after each player move. It can be placed
on any empty square on the board, and is an immovable object. No other piece can
go through it nor it can be captured. Our base goal is to be able to show the 
duck in a view on the board, and can be moved after each player move.

For the stretch goal, since the Duck acts as a blocker, every piece should not be
able to go through it and in this variant, there is no check mate (the winning
objective is to capture the king), and castling rules will be relaxed in this case.

## The Check:

We have four tests (maybe more) that we have created to account for this new change.
They are located in MoveGeneratorTest.java. These tests are:

**cannotTakeDuckPiece:** Shows that the duck piece is not able to be captured.

**undoingBringsDuckOffBoardAtStart():** When the first move in a game is undone,
the duck piece is taken off the board. (At the beginning, the duck is not shown
until it is placed on the board after the first move by white.)

**undoingDuckToLastLocation():** In any other move, when a move is being undone, 
the duck piece is sent to the last position before the move.

**takingKingEndsTheGame():** Shows that if the king is captured during any move,
it ends the game in checkmate.

## What Doesn't Work:

