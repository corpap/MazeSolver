package Project4;

/**
 * Project 4 Project4.Maze Runner
 * <p>
 * This program finds the most efficient maze path
 *
 * @author Cory Papastathis, lab sec LE1
 * @version April 4th, 2024
 */
public class InvalidMazeException extends Exception {
    //called when an invalid maze is being read from a file
    public InvalidMazeException(String message) {
        super(message);
    }
}
