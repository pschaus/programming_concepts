package basics;

import org.javagrader.Grade;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static basics.GameBoard.*;
import static org.junit.jupiter.api.Assertions.*;


@Grade
class GameBoardTest {

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testConstructorWithBoardSize4() {
        // The board:
        //     .B..
        //     ....
        //     ...A
        //     A...
        GameBoard gb = new GameBoard(4,
                new Position[]{ new Position(0,0), new Position(3,1) },
                new Position[]{ new Position(1, 3) });

        assertArrayEquals(new char[][]{
                { 'A',0,  0, 0   },
                { 0,  0,  0, 'A' },
                { 0,  0,  0, 0   },
                { 0, 'B', 0, 0   } }, gb.board );

        // The board:
        //     .B..
        //     B...
        //     ...A
        //     ....
        GameBoard gb2 = new GameBoard(4,
                new Position[]{ new Position(3,1) },
                new Position[]{ new Position(0,2), new Position(1, 3) });
        assertArrayEquals(new char[][]{
                { 0,  0,  0, 0   },
                { 0,  0,  0, 'A' },
                { 'B',0,  0, 0   },
                { 0, 'B', 0, 0   } }, gb2.board );
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testConstructorWithBoardSize6() {
        GameBoard gb = new GameBoard(6,
                new Position[]{ new Position(0,0), new Position(2,0), new Position(4,0), new Position(3,1) },
                new Position[]{ new Position(1, 3), new Position(5, 3), new Position(1, 5) });

        assertArrayEquals(new char[][]{
                { 'A',0, 'A', 0,'A', 0  },
                { 0,  0,  0, 'A', 0, 0  },
                { 0,  0 , 0,  0,  0, 0  },
                { 0, 'B', 0,  0,  0,'B' },
                { 0,  0 , 0,  0,  0, 0  },
                { 0, 'B', 0,  0,  0, 0  } }, gb.board );

        GameBoard gb2= new GameBoard(6,
                new Position[]{ new Position(2,0), new Position(4,0), new Position(3,1) },
                new Position[]{ new Position(1, 3), new Position(5, 3), new Position(1, 5), new Position(5, 5) });

        assertArrayEquals(new char[][]{
                { 0,  0, 'A', 0,'A', 0  },
                { 0,  0,  0, 'A', 0, 0  },
                { 0,  0 , 0,  0,  0, 0  },
                { 0, 'B', 0,  0,  0,'B' },
                { 0,  0 , 0,  0,  0, 0  },
                { 0, 'B', 0,  0,  0,'B' } }, gb2.board );
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
    public void testMoveOnBoardSize4() {
        // The board:
        //     .B..
        //     ....
        //     ...A
        //     A...
        GameBoard gb = new GameBoard(4,
                new Position[]{ new Position(0,0), new Position(3,1) },
                new Position[]{ new Position(1, 3) });

        gb.performLegalMove(0,0, 3,3);
        assertArrayEquals(new char[][]{
                { 0,  0,  0, 0   },
                { 0,  0,  0, 'A' },
                { 0,  0,  0, 0   },
                { 0, 'B', 0, 'A' } }, gb.board );

        // same board
        gb = new GameBoard(4,
                new Position[]{ new Position(0,0), new Position(3,1) },
                new Position[]{ new Position(1, 3) });
        gb.performLegalMove(1,3, 3,1);
        assertArrayEquals(new char[][]{
                { 'A',0,  0, 0   },
                { 0,  0,  0, 'B' },
                { 0,  0,  0, 0   },
                { 0,  0,  0, 0   } }, gb.board );
    }

    @Test
    @Grade(value = 0.5, cpuTimeout = 1)
        public void testMoveOnBoardSize6() {
        GameBoard gb = new GameBoard(6,
                new Position[]{ new Position(0,0), new Position(2,0), new Position(4,0), new Position(3,1) },
                new Position[]{ new Position(1, 3), new Position(5, 3), new Position(1, 5) });

        gb.performLegalMove(0,0, 5,5);

        assertArrayEquals(new char[][]{
                { 0,  0, 'A', 0,'A', 0  },
                { 0,  0,  0, 'A', 0, 0  },
                { 0,  0 , 0,  0,  0, 0  },
                { 0, 'B', 0,  0,  0,'B' },
                { 0,  0 , 0,  0,  0, 0  },
                { 0, 'B', 0,  0,  0, 'A'} }, gb.board );

        GameBoard gb2= new GameBoard(6,
                new Position[]{ new Position(2,0), new Position(4,0), new Position(3,1) },
                new Position[]{ new Position(1, 3), new Position(5, 3), new Position(1, 5), new Position(5, 5) });

        gb2.performLegalMove(3,1, 5,3);

        assertArrayEquals(new char[][]{
                { 0,  0, 'A', 0,'A', 0  },
                { 0,  0,  0,  0,  0, 0  },
                { 0,  0 , 0,  0,  0, 0  },
                { 0, 'B', 0,  0,  0,'A' },
                { 0,  0 , 0,  0,  0, 0  },
                { 0, 'B', 0,  0,  0,'B' } }, gb2.board );
    }


    // Small helper method to test whether a position list contains
    // a certain position. Slow and simple :)
    private static boolean isInList(ArrayList<Position> list, int x, int y) {
        for(Position p : list) {
            if (p.x==x && p.y==y) {
                return true;
            }
        }
        return false;
    }


    @Test
    @Grade(value = 0.25, cpuTimeout = 1)
    public void testLegalPositionsPieceB() {
        // The board:
        //     .B..
        //     ....
        //     ...A
        //     A...
        GameBoard board = new GameBoard(4,
                new Position[]{ new Position(0,0), new Position(3,1) },
                new Position[]{ new Position(1, 3) });

        // Get all legal positions for the piece of player B
        ArrayList<Position> legalPositions = board.getAllLegalDestinationPositions('B',1, 3);

        // Result list should contain these positions for B's piece:
        //    ....          ....           ....
        //    B...    or    ..B.    or     ....
        //    ...A          ...A           ...B
        //    A...          A...           A...
        assertEquals(3, legalPositions.size());
        assertTrue(isInList(legalPositions, 0,2));
        assertTrue(isInList(legalPositions, 2,2));
        assertTrue(isInList(legalPositions, 3,1));

        // Check some special situations:
        // No piece at the specified position:
        assertEquals(null, board.getAllLegalDestinationPositions('B',1, 1));
        // Piece belongs to player A:
        assertEquals(null, board.getAllLegalDestinationPositions('B',0, 0));
        // Position is outside the board
        assertEquals(null, board.getAllLegalDestinationPositions('B',-1, 3));
        assertEquals(null, board.getAllLegalDestinationPositions('B',0, 5));
    }

    @Test
    @Grade(value = 0.25, cpuTimeout = 1)
    public void testLegalPositionsBlockedPieceB() {
        // The board:
        //     .B..
        //     B.B.
        //     ...A
        //     A...
        GameBoard board = new GameBoard(4,
                new Position[]{ new Position(0,0), new Position(3,1) },
                new Position[]{ new Position(1, 3), new Position(0, 2), new Position(2, 2) });

        // Get all legal positions for the piece of player B at position 1,3
        ArrayList<Position> legalPositions = board.getAllLegalDestinationPositions('B',1, 3);

        // The piece of B cannot be moved anywhere
        assertEquals(0, legalPositions.size());
    }

    @Test
    @Grade(value = 0.25, cpuTimeout = 1)
    public void testLegalPositionsPieceA() {
        // The board:
        //     .B..
        //     ....
        //     ...A
        //     A...
        GameBoard board = new GameBoard(4,
                new Position[]{ new Position(0,0), new Position(3,1) },
                new Position[]{ new Position(1, 3) });

        // Get all legal positions for the piece of player A at position 0,0
        ArrayList<Position> legalPositions = board.getAllLegalDestinationPositions('A',0, 0);

        /*
         Result list should contain these positions for A's piece:
             .B..         .B..        .B.A
             ....         ..A.        ....
             .A.A         ...A        .A.A
             ....         ....        ....
        */
        assertEquals(3, legalPositions.size());
        assertTrue(isInList(legalPositions, 1,1));
        assertTrue(isInList(legalPositions, 2,2));
        assertTrue(isInList(legalPositions, 3,3));

        // Check some special situations:
        // No piece at the specified position:
        assertEquals(null, board.getAllLegalDestinationPositions('A',1, 1));
        // Piece belongs to player A:
        assertEquals(null, board.getAllLegalDestinationPositions('A',1, 3));
        // Position is outside the board
        assertEquals(null, board.getAllLegalDestinationPositions('A',1, -3));
        assertEquals(null, board.getAllLegalDestinationPositions('A',5, 0));
    }

    @Test
    @Grade(value = 0.25, cpuTimeout = 1)
    public void testLegalPositionsBoardSize6() {
        // The board:
        //     ......
        //     A.....
        //     ......
        //     ..A...
        //     ......
        //     B...A.
        GameBoard board = new GameBoard(6,
                new Position[]{ new Position(0,4), new Position(2,2), new Position(4, 0) },
                new Position[]{ new Position(0, 0) });

        // Get all legal positions for the piece of player A at position 2,2
        ArrayList<Position> legalPositions = board.getAllLegalDestinationPositions('A',2, 2);
        assertEquals(7, legalPositions.size());
        assertTrue(isInList(legalPositions, 1,1));
        assertTrue(isInList(legalPositions, 1,3));
        assertTrue(isInList(legalPositions, 0,0));
        assertTrue(isInList(legalPositions, 3,3));
        assertTrue(isInList(legalPositions, 4,4));
        assertTrue(isInList(legalPositions, 3,1));
        assertTrue(isInList(legalPositions, 5,5));
    }

    // BEGIN STRIP
    /*
    @Test
    @Grade(value = 1, cpuTimeout = 1)
    public void testVeryBigBoard() {
        int n = 19;
        GameBoard board = new GameBoard(n,
                new Position[]{ new Position(0,n-1), new Position(n/2,n/2), new Position(n-1, 0) },
                new Position[]{ new Position(0, 0) });

        ArrayList<Position> legalPositions = board.getAllLegalDestinationPositions('A',n/2, n/2);

        // not verifying all 34 positions, just some
        assertEquals(34, legalPositions.size());
        assertTrue(isInList(legalPositions, n/2-1,n/2-1));
        assertTrue(isInList(legalPositions, n/2+1,n/2+1));
        assertTrue(isInList(legalPositions, 0,0));
        assertFalse(isInList(legalPositions, n - 1, 0));
        assertFalse(isInList(legalPositions, 0, n - 1));
    }
     */
    // END STRIP
}
