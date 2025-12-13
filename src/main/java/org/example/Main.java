package org.example;

import java.util.concurrent.ForkJoinPool;

public class Main {
    public static void main(String[] args) {
        int[][] maze = {
                {1,1,1,1,1,0,1,1},
                {1,1,1,1,0,0,1,0},
                {1,1,1,1,1,1,1,1},
                {0,0,0,1,0,0,1,0},
                {1,1,1,1,1,1,1,1},
                {1,0,0,0,0,0,0,1},
                {1,1,1,1,1,1,1,1},
                {1,0,1,0,1,0,1,1}
        };

        // Create UI
        MazeUI ui = new MazeUI(maze);

        // Use the common ForkJoinPool
        ForkJoinPool pool = ForkJoinPool.commonPool();

        // MazeParallelWithUI is the version that takes the UI
        MazeParallel task = new MazeParallel(maze, 0, 0, ui);

        // Start solving
       boolean  result =  pool.invoke(task);

        System.out.println("Solution found: " + result );
    }
}
