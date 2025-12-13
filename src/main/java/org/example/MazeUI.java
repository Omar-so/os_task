package org.example;

import javax.swing.*;
import java.awt.*;

/**
 * Draws the board first using the provided maze[][] and exposes markCell(row,col,color)
 * to update cells as threads visit them. Walls remain black and are never overwritten.
 */
public class MazeUI extends JFrame {

    int n;
    CellPanel[][] cells;
    int[][] maze;

    public MazeUI(int[][] maze) {
        this.maze = maze;
        this.n = maze.length;

        setTitle("Maze Threads Visualizer");
        setSize(700, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new GridLayout(n, n));
        cells = new CellPanel[n][n];

        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                CellPanel cp = new CellPanel(r, c);
                cells[r][c] = cp;
                add(cp);
            }
        }

        // draw initial board (walls/open/start/end)
        SwingUtilities.invokeLater(this::drawInitialBoard);

        setVisible(true);
    }

    private void drawInitialBoard() {
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                if (maze[r][c] == 0) {
                    cells[r][c].setColor(Color.BLACK); // wall
                } else {
                    cells[r][c].setColor(Color.WHITE); // open
                }
                // start and end override
                if (r == 0 && c == 0) {
                    cells[r][c].setColor(new Color(144,238,144)); // light green start
                    cells[r][c].setLabel("S");
                } else if (r == n - 1 && c == n - 1) {
                    cells[r][c].setColor(new Color(240,128,128)); // light coral end
                    cells[r][c].setLabel("E");
                }
            }
        }
    }

    /**
     * Called by solver threads to mark a visited cell. This will NOT overwrite walls.
     * Uses SwingUtilities.invokeLater internally.
     */
    public void markCell(int row, int col, Color color) {
        if (!inBounds(row, col)) return;
        if (maze[row][col] == 0) return;

        SwingUtilities.invokeLater(() -> {
            if ((row == 0 && col == 0) || (row == n - 1 && col == n - 1)) {
                cells[row][col].setOverlay(color);
            } else {
                cells[row][col].setColor(color);
                cells[row][col].setLabel(null);
            }
        });
    }

    /**
     * Mark final path cell (could be called multiple times along recursion unwinding).
     * We use bright green to indicate final path.
     */
    public void markPath(int row, int col) {
        if (!inBounds(row, col)) return;
        if (maze[row][col] == 0) return;

        SwingUtilities.invokeLater(() -> {
            cells[row][col].setColor(new Color(30,144,255)); // deepskyblue for path
            cells[row][col].setLabel(null);
        });
    }

    private boolean inBounds(int r, int c) {
        return r >= 0 && c >= 0 && r < n && c < n;
    }

    static class CellPanel extends JPanel {
        Color cellColor = Color.WHITE;
        String label = null;
        Color overlay = null;
        final int row, col;

        CellPanel(int row, int col) {
            this.row = row;
            this.col = col;
            setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        }

        void setColor(Color c) {
            this.cellColor = c;
            repaint();
        }

        void setLabel(String s) {
            this.label = s;
            repaint();
        }

        void setOverlay(Color c) {
            this.overlay = c;
            repaint();
        }

        @Override
        public void paintComponent(Graphics g) {
            super.paintComponent(g);
            // background
            g.setColor(cellColor);
            g.fillRect(0, 0, getWidth(), getHeight());

            // overlay small circle for thread on top (if exists)
            if (overlay != null) {
                int w = getWidth();
                int h = getHeight();
                int size = Math.min(w, h) / 3;
                g.setColor(overlay);
                g.fillOval((w - size) / 2, (h - size) / 2, size, size);
            }

            // label (S/E or nothing)
            if (label != null) {
                g.setColor(Color.BLACK);
                g.setFont(g.getFont().deriveFont(Font.BOLD, Math.min(getWidth(), getHeight()) / 3f));
                FontMetrics fm = g.getFontMetrics();
                int tw = fm.stringWidth(label);
                int th = fm.getAscent();
                g.drawString(label, (getWidth() - tw) / 2, (getHeight() + th) / 2 - 4);
            }
        }
    }
}
