# M9 Submission

## Group:

Benji Kallen (bkallencf) - configured DuckGame

Joseph Altareb (youmanyousef)

Radin Gumban (raiden1349) - worked on Duck Model / added its psuedoLegalMoves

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

The views aren't perfect: The display messages are still not context aware 
(say for example, stalemate still says draw, when it really should be a win.)
Another thing: the views are slow and clunky - the original AI-gen design from M7 was
a bit faulty in that manner and could have used a little more tweaking before this project.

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

### Radin ###

**1.:** No coding agents / tools were used in project.

**2.:** Based on my contribution to the project, I've found out that by creating
a new Duck Piece in the project, I realized that we need to add a new Color
enum for it to work. The duck can be moved by both players, so it wouldn't work
for it have the color White or Black. Furthermore, changing color everytime
to determine whether or not whose turn it is to move the duck could introduce
problems with sideToMove. What also happened was that for PieceGylphs and other 
views, most switch statements won't work because we introduced a new piece, so that
had to be accounted for as well.

**3.:** N/A (No coding agents were used, so no requests were made)

**4.:** move.Duck is a new Move constructor that determines the duck's move in the game.
It is similar to move.quiet, but instead, the piece will always be a duck, no matter
what happens. The reason why we want to distinguish this from move.quiet is because of its
differing rules and states than other pieces. Another place is the addition of the duck
piece in the views. Since we are adding a new piece here, we need to update the views and the
glyphs to account for this, so we looked up the unicode for a duck and added it onto the board.

### Joseph ###

1. I used Google Antigravity / Gemini 4 for SwingView.
2. The first part that broke was the Tests that were already in place for the current Game controller. At first, I thought that I would have to break or remove tests to make the game work, however Benji answered that it could be easier if we created the tests for a brand new Game controller, DuckGame. I added the new Tests, without deleting the old ones. The tests are listed above. The hardest part was dealing with the views that were already made. SwingView didn't know how to deal with switching between players, it only knew White and Black. Another problem that arose was that the Duck move would get stuck in the beginning of the game.
3. I requested Gemini to Update SwingView; update it so that it is aware of the Duck, visually and so that it renders its moves, and make sure that it could play both Game and DuckGame games. 
4. with Color.Duck, the view is able to work with it - It's able to guard against the typical edge cases like "promoting" the duck (can't happen), skipping turn order, and rendering on the board. Another thing that's important is the end game -> in the switch statement for status at line ~467, The game ends depending on which game is played on the fly -> is the game an instance of DuckGame or Game? That determines whether a taken King/stalemate or a checkmate wins the game, respectively.