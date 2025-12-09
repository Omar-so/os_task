package org.example;

import java.util.concurrent.ForkJoinPool;

public class Main {
    public static void main(String[] args) {

        // ------------ TEST 1: Simple solvable maze --------------
        int[][] maze1 = {
                {1, 1, 0},
                {1, 1, 1},
                {0, 1, 1}
        };

        testMaze("Test 1 (Solvable Maze)", maze1);


        // ------------ TEST 2: Blocked maze ----------------------
        int[][] maze2 = {
                {1, 1, 0},
                {0, 0, 1},
                {0, 1, 1}
        };

        testMaze("Test 2 (Unsolvable Maze)", maze2);


        // ------------ TEST 3: 1x1 maze (always solvable) ---------
        int[][] maze3 = {
                {1}
        };

        testMaze("Test 3 (Single Cell Maze)", maze3);


        // ------------ TEST 4: Larger deeper maze -----------------
        int[][] maze4 = {
                {1, 1, 1, 0, 1},
                {1, 0, 1, 1, 1},
                {1, 1, 1, 0, 1},
                {0, 0, 1, 1, 1},
                {1, 1, 1, 0, 1}
        };

        testMaze("Test 4 (Large Maze)", maze4);

    }

    private static void testMaze(String testName, int[][] maze) {
        System.out.println("---- " + testName + " ----");

        MazeParallel task = new MazeParallel(maze, 0, 0);
        ForkJoinPool pool = new ForkJoinPool();  // you can specify #threads if you want

        boolean result = pool.invoke(task);

        System.out.println("Maze result: " + result);
        System.out.println();
    }
}
