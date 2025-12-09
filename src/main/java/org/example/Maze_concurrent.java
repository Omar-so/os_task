package org.example;

import java.util.concurrent.*;

public class Maze_concurrent {

    ThreadPoolExecutor executor;
    int[][] maze;

    public Maze_concurrent(int coreThreads, int maxThreads, int[][] maze) {

        executor = new ThreadPoolExecutor(
                coreThreads,
                maxThreads,
                60, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(),
                new ThreadPoolExecutor.CallerRunsPolicy()
        );

        this.maze = maze;
    }

    public boolean isSolution(int row, int col) throws Exception {

        if (row < 0 || col < 0 || row >= maze.length || col >= maze[0].length)
            return false;

        if (maze[row][col] == 0)
            return false;

        if (row == maze.length - 1 && col == maze[0].length - 1)
            return true;

        Callable<Boolean> rightCall = () -> isSolution(row, col + 1);
        Callable<Boolean> downCall  = () -> isSolution(row + 1, col);

        Future<Boolean> futureRight = executor.submit(rightCall);
        Future<Boolean> futureDown  = executor.submit(downCall);

        return futureRight.get() || futureDown.get();
    }

    public void shutdown() {
        executor.shutdown();
    }
}
