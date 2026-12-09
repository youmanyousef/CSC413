1. Group. 

Alone

2. Tools. 

Google Antigravity + Gemini 4 Hydrogen

3. The gap. Before you changed anything: what your engine didn't remember, and which classes the change would touch. Then: which of those it actually touched, and anything you missed.

I didn't write down exactly what it didn't have, but at first I thought I would need to change `Game` and `Board` to change the rules for en passant and castling. Unfortunately, since `Piece`'s are stateless, and can't hold onto information, they can't dictate these rules without knowing about the board and the state of the game.

I ended up editing `Move` as well, and creating tests for each. `Move` needed an extra enum to distinguish normal moves and special moves.

4. Requests. Each request you gave the agent, word for word, and what came back.

Prompt 1: Write me a test for en passant and castling rules.

It came back with `SpecialMovesTest.java` - then I needed to implement the moves. It thought of a few edge cases - checking for legality, if the opposing pawn was just moved, if it expires after one turn, if undoing the move works. It checked for queenside and kingside castling. Neither move can expose the King.

I created an implementation for these moves, and I asked AI to look over my work. Prompt 2: Can you look at my Game.legalMoves() method? I tried manually adding the en passant rules there

Abridged:
```
Bugs in Game.legalMoves()
Crashes when history is empty (line 75)
Off-by-one rank numbers (line 78)
Missing two-square advance check (lines 79–81)
Comparing Position with == instead of .equals() (lines 89–90)
Adds a move even when take is false
```
It then went and fixed these bugs for me.

Prompt 3: Can you take a look at BoardFactory.fromFen, and see if it loads in all fields? Pieces, side to move, castling rights, en passant? You can ignore the last two - halfmove clock and move number.

Answer: No, it only loads the pieces (field 1) and ignores the rest:

Pieces: Loaded. BoardFactory.fromFen takes `fen.trim().split("\\s+")[0]` and parses the 8 /-separated ranks onto the returned Board.

Prompt 4: Right now, only BoardFactory takes in FEN strings. If I were to take in these fields, and not store them in Board, would I need to implement a GameFactory or something similar to create games?

Answer: You have two natural options in this codebase:
- GameFactory in factory/
   Matches
   PieceFactory and
   BoardFactory, which keep FEN/string parsing at the factory boundary:
   GameFactory.fromFen(String fen) splits the FEN fields:
   Field 1 → delegates to
   BoardFactory.fromFen
   Field 2 → Color (w / b)
   Field 3 → initial castling rights (KQkq / -)
   Field 4 → initial en passant target square (- or e.g. e3)
   Calls a Game(...) constructor with those values.
   (Note: since
   Game already imports BoardFactory, having GameFactory import Game introduces a mutual dependency between factory and engine. That compiles fine in Java, though some designs avoid it.)
- Game.fromFen(String fen) on Game
   A static factory method directly on
   Game:
   Still delegates field 1 to
   BoardFactory.fromFen, and parses fields 2–4 inside Game.fromFen.
   Keeps the package dependency one-way (engine → factory → model) and avoids exposing extra constructor parameters if you only want them set from FEN.

Prompt 5: How would I go about creating a Game using Game.fromFen(String fen)?

Answer:
- Keep the existing constructors working by delegating to a constructor (which can be private if only fromFen needs it) that takes the extra initial FEN state:
- Parse the FEN in Game.fromFen(String fen) and call that constructor:
- Use those fields in Game.

It also generated the code that I ended up using for this implementation. It was great because it also made regular games work, and perft work with working game states pulled in from FEN. I also adapted this to work with Fen.java too, to match the spec given by the handout.

Prompt 6: Generate a Perft Test, and show me what that would look like. Create at least three test cases: 
- starting position with a depth of 4 (20 400 8,902 197,281), 
- Kiwipete scenario `"r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq -"` with a depth of 3 (48 2,039 97,862), and
- `"8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1"` with a depth of 4 (14 191 2,812 43,238).

Answer: it generated the Test, which I then adapted to Perft.java. 

5. The first red. Your first Kiwipete run: the counts you got against the published ones.

I created the perft test after implementing everything, so I didn't see the red at all.

6. A bug perft found. The depth, the move whose count differed, expected and actual, the position you reached by dividing, the cause, and the fix. If perft never failed after your first change, break one rule on purpose (for example, allow castling through an attacked square), report which count changed and by how much, and revert it.

I didn't get to see perft bugs.

7. Review. At least three places in the diff that matter, each with a file and line: what it does, how you checked it, and your decision (kept, changed, or rejected).

-

8. Comparison. How a groupmate (or a second run) stored castling rights and the en passant square, and which you'd rather maintain, and why.

Worked alone.