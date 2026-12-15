package edu.sfsu.csc413.chess;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.DuckGame;
import edu.sfsu.csc413.chess.engine.Fen;
import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.view.*;

import java.util.List;
import java.util.Scanner;

/**
 * Entry point.
 *
 * <p>At M0 this does nothing but prove the toolchain works. It grows into the
 * real launcher as the engine appears underneath it.
 */

public final class Main {
    public static void main(String[] args) {

        System.out.println("CSC 413 Chess — environment OK.");
        Scanner scanner = new Scanner(System.in);
        Board board = BoardFactory.standard();
        String variant;
        String choice;
        if (args.length > 1) {
            choice = args[0];
            variant = args[1];
        } else {
            System.out.println("Enter your game variant - 'duck' for Duck Chess, anything else for regular Chess: ");
            variant = scanner.hasNextLine() ? scanner.nextLine().trim().toLowerCase() : "";
            System.out.println("Enter your view - 'swing' for SwingView, 'color' for ColorView, 'emoji' for EmojiView, anything else for 'ConsoleView': ");
            choice = scanner.hasNextLine() ? scanner.nextLine().trim().toLowerCase() : "";
        }
        Game game = switch (variant) {
            case "duck" -> new DuckGame();
            default -> new Game();
        };
        BoardView view = switch (choice) {

            case "swing" -> new SwingView(); //(game instanceof DuckGame) ? new DuckSwingView() : new SwingView()
            case "emoji" -> new EmojiView();
            case "color" -> new ColorView();
            default -> new ConsoleView();
        };
        //game = Fen.load("d3r2k/8/8/8/8/8/8/R3K2R");
        //game = Fen.load("4r1pk/6Pp/7P/8/8/8/8/R3K2R");
        game = Fen.load(BoardFactory.START_FEN);
        GameController controller = new GameController(game, view);
        controller.start();

    }

    private Main() {
    }
}
