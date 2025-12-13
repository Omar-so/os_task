package org.example;

import java.util.concurrent.*;

public class Maze_concurrent {

    ThreadPoolExecutor executor;
    int[][] maze;

    public Maze_concurrent(int coreThreads, int[][] maze) {
        executor = new ThreadPoolExecutor(
                coreThreads,
                Runtime.getRuntime().availableProcessors(),
                60, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(),
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
        this.maze = maze;
    }

    public boolean isSolution(int row, int col) throws Exception {
        long tid = Thread.currentThread().getId();
        System.out.println("Thread " + tid + " entering cell (" + row + "," + col + ")");

        if (row < 0 || col < 0 || row >= maze.length || col >= maze[0].length) {
            System.out.println("Thread " + tid + " out of bounds at (" + row + "," + col + ")");
            return false;
        }

        if (maze[row][col] == 0) {
            System.out.println("Thread " + tid + " hit dead end at (" + row + "," + col + ")");
            return false;
        }

        if (row == maze.length - 1 && col == maze[0].length - 1) {
            System.out.println("Thread " + tid + " reached destination at (" + row + "," + col + ")");
            return true;
        }

        Callable<Boolean> rightCall = () -> {
            System.out.println("Thread " + tid + " spawning right thread for (" + row + "," + (col + 1) + ")");
            return isSolution(row, col + 1);
        };

        Callable<Boolean> downCall = () -> {
            System.out.println("Thread " + tid + " spawning down thread for (" + (row + 1) + "," + col + ")");
            return isSolution(row + 1, col);
        };

        Future<Boolean> futureRight = executor.submit(rightCall);
        Future<Boolean> futureDown = executor.submit(downCall);

        boolean r = false, d = false;
        try {
            r = futureRight.get();
            System.out.println("Thread " + tid + " right result for (" + row + "," + col + "): " + r);
        } catch (CancellationException | InterruptedException e) {
            System.out.println("Thread " + tid + " right task cancelled/interrupted at (" + row + "," + col + ")");
        }

        try {
            d = futureDown.get();
            System.out.println("Thread " + tid + " down result for (" + row + "," + col + "): " + d);
        } catch (CancellationException | InterruptedException e) {
            System.out.println("Thread " + tid + " down task cancelled/interrupted at (" + row + "," + col + ")");
        }

        boolean result = r || d;
        System.out.println("Thread " + tid + " leaving cell (" + row + "," + col + ") with result: " + result);
        return result;
    }

    public void shutdown() {
        System.out.println("Shutting down executor");
        executor.shutdown();
    }
}
