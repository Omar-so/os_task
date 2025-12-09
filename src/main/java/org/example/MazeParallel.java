package org.example;

import java.util.concurrent.RecursiveTask;

public class MazeParallel extends RecursiveTask<Boolean> {

    private final int[][] maze;
    private final int row;
    private final int col;

    public MazeParallel(int[][] maze, int row, int col) {
        this.maze = maze;
        this.row = row;
        this.col = col;
    }

    @Override
    protected Boolean compute() {

        if (row < 0 || col < 0 || row >= maze.length || col >= maze[0].length)
            return false;

        if (maze[row][col] == 0)
            return false;

        if (row == maze.length - 1 && col == maze[0].length - 1)
            return true;

        MazeParallel rightTask = new MazeParallel(maze, row, col + 1);
        MazeParallel downTask  = new MazeParallel(maze, row + 1, col);

        rightTask.fork();

        boolean downResult = downTask.compute();

        boolean rightResult = rightTask.join();

        return downResult || rightResult;
    }
}
// we must study ood