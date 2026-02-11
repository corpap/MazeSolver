package Project4;

/**
 * Project 4 Project4.Maze Runner
 * <p>
 * This program finds and prints the most efficient maze path
 *
 * @author Cory Papastathis, lab sec LE1
 * @version April 4th, 2024
 */
public class Maze { // contains all fields representing a 2 dimensional maze
    private final int[] end; //integer array with end coordinate
    private final char[][] grid; //2-dimensional char array representing the maze
    private final String name;  //maze name
    private int[][] path;  //2-dimensional int array of maze solution moves
    private final int[] start; //integer array with start coordinate
    public Maze(String name, char[][] grid, int[] start, int[] end) {
        this.name = name;
        this.grid = grid;
        this.start = start;
        this.end = end;
        this.path = null;
    }
    public int[] getEnd() {
        return end;
    }
    public char[][] getGrid() {
        return grid;
    }
    public String getName() {
        return name;
    }
    public int[][] getPath() {
        return path;
    }
    public int[] getStart() {
        return start;
    }

    public void setPath(int[][] path) {
        this.path = path;
    }

    public String pathString() { // This method returns the String representing the Project4.Maze solution when called
        StringBuilder sb = new StringBuilder();
        sb.append(getName() + "\n");
        sb.append("Moves: " + getPath().length + "\n");
        sb.append("Start\n");
        for (int[] move : getPath()) {
            sb.append(move[0] + "-" + move[1] + "\n");
        }
        sb.append("End");
        return sb.toString();
    }

    public String toString() { //Returns the String representation of this Project4.Maze (Ws and Ps) when called
        StringBuilder br = new StringBuilder();
        br.append(getName() + "\n");
        br.append("Start: " + getStart()[0] + "-" + getStart()[1] + "\n");
        br.append("End: " + getEnd()[0] + "-" + getEnd()[1] + "\n");
        // this next part wrong wait maybe not
        for (char[] row : grid) {
            for (char charr : row) {
                br.append(charr);
            }
            br.append("\n");
        }
        return br.toString();
    }
}
