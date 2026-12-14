1. Group. Every member's name and GitHub username, and the part each one owns.

Joseph Altareb - youmanyousef - Controller and Game, any other rules

Radin Gumban - raiden1349 - Legal moves, and Duck model

Benji Kallen - bkallencf - Turn order and updating Board Views

2. The idea. One sentence.

Duck Chess - a strange variant of chess where you get to move a Duck piece per turn. 
3. Why it's interesting. To you: what you want to learn by building it.

It touches on the major milestones we've built all semester - testing if the design principles we've implemented actually work. A simple addition of a piece and a game rule shouldn't involve refactoring at all.

4. Base goal. The smallest version you will show on demo day. 

A Duck piece sitting in plain view on the board. It should be able to move right after the players "real" move, and vice versa for the opponent.

5. Stretch goal. What you'll add if the base goal works. This is the extra credit (below).

The Duck piece acts as a blocker - no piece can go through it. There's also no check mate (this will require some refactoring), you must _capture_ the King piece to win. Castling rules are relaxed.

6. How you'll know it works. The test or oracle for the base goal, and for the stretch.

Test that the piece shows up on the board.

Test that pieces can't move onto the square the Duck sits on. Also test that sliders/steppers can't take the Duck. 

7. What it breaks. The assumption in your engine that this idea challenges, and the classes you expect it to touch. Use the questions from session 20 §3.

We will have to redo all the tests that involve leaving the King in check - either by removing them or moving to another edge case. We expect to touch most of the Test Cases, but no Models. We will create a Duck model class, and edit the controllers to change the rules of the game. 

8. Risk. What could stop you, and what you'll show if it does.

Changing the test cases could prove to be difficult, and may introduce new bugs that could be hard to fix in the week following demo day. 