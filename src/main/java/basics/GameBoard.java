package basics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Objects;

/**
 * Let us consider a simple game that is played on a square-shaped board,
 * like in chess. This game is played by two players A and B. Each player
 * has multiple pieces on the board.
 *
 * Here is the visualization of a board of size 4x4 with two
 * pieces of player A and one piece of player B:
 *     .B..
 *     ....
 *     ...A
 *     A...
 *
 * We express the position of a piece in a coordinate system
 * where the x coordinate gives the horizontal position of the
 * piece on the board and y coordinate gives the vertical position.
 * The bottom left corner of the board has position x=0,y=0.
 * In the example above, player B's piece is at position x=1,y=3.
 *
 * Here are the rules to move a piece:
 *  - a piece cannot move out of the board,
 *  - a piece can only move on a diagonal line
 *    (horizontal distance moved = vertical distance moved),
 *  - a piece can move any number of squares, at least one, but it cannot
 *    jump over other pieces,
 *  - a piece can only move to an empty position or to a position occupied
 *    by a piece of the opponent player.
 *
 *  In the above example, the piece of B could be moved to one
 *  of the three following positions:
 *     ....          ....           ....
 *     B...    or    ..B.    or     ....
 *     ...A          ...A           ...B
 *     A...          A...           A...
 *
 *  In the following example, player B has two pieces on the board.
 *  The piece of B at position x=1,y=3 can only be moved to x=2,y=2:
 *     .B..        ....
 *     B.A.   =>   B.B.
 *     ...A        ...A
 *     A...        A...
 *
 *  In our examples, we used a board of size 4x4, but the implementation
 *  should work with any board size. The board is always square shaped.
 */
public class GameBoard {

    // The board to initialize in the constructor
    // The element board[y][x] of the array represents the content
    // of the board at position x,y.
    char board[][];

    /**
     * An object of this class represents a position on the board.
     */
    public static class Position {
        int x, y;

        public Position(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    /**
     * Constructor for a board of size boardSize x boardSize.
     * The arrays playerAPieces and playerBPieces contain the
     * initial positions of the pieces of the two players.
     *
     * You can assume that boardSize is always greater than 0.
     * You can assume that all initial positions are legal and different.
     *
     * The pieces of player A must be represented by the character 'A' and
     * the pieces of player B must be represented by the character 'B' in
     * the member variable 'board'. Unoccupied positions in the board should be 0.
     */
    public GameBoard(int boardSize, Position[] playerAPieces, Position[] playerBPieces) {
        // TODO
        // BEGIN STRIP
        board = new char[boardSize][boardSize];

        for (Position p : playerAPieces) {
            board[p.y][p.x] = 'A';
        }

        for (Position p : playerBPieces) {
            board[p.y][p.x] = 'B';
        }
        // END STRIP
    }

    /**
     * This method moves a piece from position (fromX, fromY) to position (toX, toY).
     * The content of the board is changed accordingly.
     *
     * You can assume that the move is legal, i.e., it respects all the rules of the game.
     * You don't need to verify whether the path of the piece to the destination
     * positon is blocked, etc.
     *
     * (Hint: this method is very easy to implement.)
     */
    public void performLegalMove(int fromX, int fromY, int toX, int toY) {
        // TODO
        // BEGIN STRIP
        board[toY][toX] = board[fromY][fromX];
        board[fromY][fromX] = 0;
        // END STRIP
    }

    // BEGIN STRIP
    private boolean isOutsideBoard(int x, int y) {
        return x < 0 || y < 0 || x >= board.length || y >= board.length;
    }
    // END STRIP

    /**
     * This method returns, for a piece located at position (px,py),
     * the list of ALL positions to which the piece can be moved
     * following the rules described above.
     *
     * This method must NOT modify the board. It should only return
     * the legal positions to which the piece can be moved.
     *
     * @param player The player who holds the piece located at (px,py), will be 'A' or 'B'.
     * @param px The x position of the piece to move.
     * @param py The y position of the piece to move.
     * @return the list of all legal positions to which the piece
     * can be moved. The list must be empty if the piece cannot
     * be moved anywhere. If there is no piece at the specified position (px, py),
     * if the position is outside the board, or if the piece does not belong to
     * the player, the method must return null.
     */
    public ArrayList<Position> getAllLegalDestinationPositions(char player, int px, int py) {
        // TODO
        // STUDENT return null;

        // BEGIN STRIP
        if (isOutsideBoard(px, py) || player != board[py][px]) {
            return null;
        }

        ArrayList<Position> positions = new ArrayList<>();

        // You could also write a method to avoid repeating the nearly
        // same code four times...

        for (int i = 1; ; i++) {
            int x = px + i;
            int y = py + i;
            if (isOutsideBoard(x, y) || board[y][x] == player) {
                break; // outside board or occupied by own piece
            } else {
                positions.add(new Position(x, y));
                if (board[y][x] != 0) {
                    break; // occupied by opponent's piece
                }
            }
        }

        for (int i = 1; ; i++) {
            int x = px - i;
            int y = py + i;
            if (isOutsideBoard(x, y) || board[y][x] == player) {
                break; // outside board or occupied by own piece
            } else {
                positions.add(new Position(x, y));
                if (board[y][x] != 0) {
                    break; // occupied by opponent's piece
                }
            }
        }

        for (int i = 1; ; i++) {
            int x = px + i;
            int y = py - i;
            if (isOutsideBoard(x, y) || board[y][x] == player) {
                break; // outside board or occupied by own piece
            } else {
                positions.add(new Position(x, y));
                if (board[y][x] != 0) {
                    break; // occupied by opponent's piece
                }
            }
        }

        for (int i = 1; ; i++) {
            int x = px - i;
            int y = py - i;
            if (isOutsideBoard(x, y) || board[y][x] == player) {
                break; // outside board or occupied by own piece
            } else {
                positions.add(new Position(x, y));
                if (board[y][x] != 0) {
                    break; // occupied by opponent's piece
                }
            }
        }

        return positions;
        // END STRIP
    }

    /**
     * Small example
     */
    public static void main(String[] args) {
        // The board:
        //     .B..
        //     ....
        //     ...A
        //     A...
        GameBoard board = new GameBoard(4,
                new Position[]{new Position(0, 0), new Position(3, 1)},
                new Position[]{new Position(1, 3)});

        // Get all legal positions for the piece of player B
        ArrayList<Position> legalPositions = board.getAllLegalDestinationPositions('B',1, 3);
        System.out.println("List of legal positions:");
        for (Position pos : legalPositions) {
            System.out.println(pos.x + ", " + pos.y);
        }
    }
}
