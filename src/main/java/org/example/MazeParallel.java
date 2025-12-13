package org.example;

import java.awt.*;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class MazeParallel extends RecursiveTask<Boolean> {

    private final int[][] maze;
    private final int row, col;
    private final MazeUI ui;

    public MazeParallel(int[][] maze, int row, int col, MazeUI ui) {
        this.maze = maze;
        this.row = row;
        this.col = col;
        this.ui = ui;
    }

    @Override
    protected Boolean compute() {

        if (row < 0 || col < 0 || row >= maze.length || col >= maze[0].length) return false;
        if (maze[row][col] == 0) return false;

        long tid = Thread.currentThread().getId();
        ui.markCell(row, col, colorForThread(tid));

        if (row == maze.length - 1 && col == maze[0].length - 1) {
            ui.markPath(row, col);
            return true;
        }

        MazeParallel rightTask = new MazeParallel(maze, row, col + 1, ui);
        MazeParallel downTask = new MazeParallel(maze, row + 1, col, ui);

        invokeAll(rightTask, downTask);

        boolean r = rightTask.join();
        boolean d = downTask.join();

        return r || d;
    }

    private static final Color[] palette = {
            Color.RED, Color.BLUE, Color.GREEN, Color.ORANGE,
            Color.MAGENTA, Color.CYAN, Color.PINK, Color.YELLOW,
            new Color(66, 36, 17), new Color(72, 61, 139)
    };

    private static Color colorForThread(long id) {
        return palette[(int) (id % palette.length)];
    }


}
