package Project4;

import Project4.InvalidMazeException;
import Project4.Maze;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Project 4 Project4.Maze Runner
 * <p>
 * This program finds the most efficient maze path
 *
 * @author Cory Papastathis, lab sec LE1
 * @version April 4th, 2024
 */
public class MazeSolver { //creates a new maze from a file, solves the maze, and writes that solution to a file
    private Maze maze;  //maze object to store the maze

    public MazeSolver() {
        this.maze = null;
    }

    public void readMaze(String filename) throws InvalidMazeException, IOException {
        try {
            BufferedReader br = new BufferedReader(new FileReader(filename));
            int[] start = new int[2];
            int[] end = new int[2];
            //char[][] maz = new char[0][];
            ArrayList<char[]> maz = new ArrayList<>();
            String name = null;
            String line;
            String[] lineArray;
            char[] charArray;
            int numSquares = 0;
            int num = 0;
            int row = 0;
            boolean startInMaze = false;
            boolean endInMaze = false;

            while ((line = br.readLine()) != null) {
                if (num == 0) {
                    if (line.contains("Start: ") || line.contains("End: ") || line.isEmpty()) {
                        throw new InvalidMazeException("Name is missing");
                    }
                    name = line;
                } else if (num == 1) {

                    if (line.contains(".")) {
                        throw new InvalidMazeException("Only integer values accepted");
                    }
                    if (!line.contains("Start: ")) {
                        throw new InvalidMazeException("Start value missing/bad formatting");
                    }

                    try {
                        String[] spl = line.split("-");
                        start[0] = Integer.parseInt(spl[0].substring(7));
                        start[1] = Integer.parseInt(spl[1]);

                    } catch (Exception e) {
                        throw new InvalidMazeException("Invalid Start");
                    }
                } else if (num == 2) {
                    if (line.contains(".")) {
                        throw new InvalidMazeException("Only integer values accepted");
                    }
                    if (!line.contains("End: ")) {
                        throw new InvalidMazeException("End value missing/bad formatting");
                    }

                    try {
                        String[] spl = line.split("-");
                        end[0] = Integer.parseInt(spl[0].substring(5));
                        end[1] = Integer.parseInt(spl[1]);
                    } catch (Exception e) {
                        throw new InvalidMazeException("Invalid End");
                    }
                } else {  // all the actual maze lines

                    lineArray = line.split(",");
                    if (num == 3) { // getting the number of squares from the first line
                        numSquares = lineArray.length;   // why is this purple
                    }

                    if (numSquares != lineArray.length) {
                        throw new InvalidMazeException("Not rectangle shaped");
                    } else {
                        for (String letter : lineArray) {
                            if (!letter.equals("P") && !letter.equals("W")) { // makes sure theirs only W and P
                                throw new InvalidMazeException("Project4.Maze can only contain W and P");
                            }
                        }

                        for (int i = 0; i < lineArray.length; i++) {
                            if (row == start[0] && i == start[1] && lineArray[i].equals("P")) {
                                startInMaze = true;
                            }
                            if (row == end[0] && i == end[1] && lineArray[i].equals("P")) {
                                endInMaze = true;
                            }
                        }

                        charArray = new char[lineArray.length];
                        for (int i = 0; i < charArray.length; i++) {
                            String hi = lineArray[i]; // Get the current string from lineArray
                            charArray[i] = hi.charAt(0);
                        }
                        maz.add(charArray);
                        row++;
                    }
                }
                num++;
            }

            br.close();
            char[][] mazArray = maz.toArray(new char[maz.size()][]);

            if (startInMaze && endInMaze) {
                this.maze = new Maze(name, mazArray, start, end);
            } else {
                throw new InvalidMazeException("End or start square is not in the maze or is not P");
            }

        } catch (IOException e) {
            throw new IOException();
        } catch (Exception e) {
            throw new InvalidMazeException("There is a problem with that file or maze");
        }
        //System.out.println(this.maze.toString());
    }

    public void solveMaze() {
        // arraylist containing Integer arrayLists that hold ds's. each arraylist within the arraylist hols minimum 3 #s
        // 1st will be the row of the decision square, 2nd will be the column, and any following are directions
        ArrayList<ArrayList<Integer>> decisionSquares = new ArrayList<>();
        // this is a copy of the above except they never get removed
        ArrayList<ArrayList<Integer>> dsArchive = new ArrayList<>();
        // an Integer array representing which square we are currently on
        int[] currentSquare;
        // an Integer array representing the square we were last on
        int[] previousSquare = null;
        // this represents which direction to move in
        int direction = 0;
        // an arrayList of integers that hold the Arraylist(containing location and path options) for that square
        ArrayList<Integer> disSquare = new ArrayList<>();
        // a flag to put up if we reached end square
        boolean reachedEnd = false;
        // for checking if we've seen this ds before
        boolean seenBefore = false;
        // these make the code closer to english and easier to read
        int[] upMove = new int[0];
        int[] rightMove = new int[0];
        int[] downMove = new int[0];
        int[] leftMove = new int[0];

        int hailMary = 0;
        // new shit for step counter
        ArrayList<int[]> gold = new ArrayList<>(); // each inner array is a coordinate on the shortest path
        ArrayList<int[]> optimizer = new ArrayList<>(); // finds shorter route after finding exit square
        ArrayList<ArrayList<Integer>> copyDecisionSquares = new ArrayList<>(); // to check if we need to reset optimizer
        int bs = 0; // to only set copyDecisionSquares once
        int best = 0; // keeps track of the step number of the current golden path
        int disIndex = 0; // keeps track of which index in gold the ds is at

        int first = 0;
        boolean once = false;
        currentSquare = maze.getStart();
        int currentRow;
        int currentCol;
        gold.add(currentSquare); // adds the starting square // removed it after

        while (true) {

            // break statement was here


            currentRow = currentSquare[0];
            currentCol = currentSquare[1];
            disSquare =  makeArrayList(currentSquare, previousSquare);
            if (disSquare.size() >= 3) {
                direction = disSquare.get(2); // setting the direction to the 3rd element in disSquare
            }
            if (first == 0) {
                gold.remove(0);
            }

            leftMove = new int[]{currentRow, currentCol - 1};
            rightMove = new int[]{currentRow, currentCol + 1};
            upMove = new int[]{currentRow - 1, currentCol};
            downMove = new int[]{currentRow + 1, currentCol};

            if (disSquare.size() == 2) {
                // we are now at a dead end or the exit, so we backtrack to the last decision square


                if (!reachedEnd) { // these two are about to be removed
                    gold.add(currentSquare);
                }
                if (reachedEnd) { // only want this if also coming from dead end?
                    if (once) {
                        optimizer.add(currentSquare); //i cannot figure out why this is here. wait
                    }
                    once = true;
                }
                int[] placeHolder = currentSquare; // so after we move to a ds right here I can see if we came from exit



                int indexLast = decisionSquares.size() - 1; // the last index of decisionSquares

                if (indexLast >= 0) {
                    // here we set previousSquare to the most recently found DS
                    previousSquare = new int[]{decisionSquares.get(indexLast).get(0),
                            decisionSquares.get(indexLast).get(1)};
                    // and here we start down (one of) the path that we didn't take last time
                    int oneDirectionLol = decisionSquares.get(indexLast).get(2); //dir we will go from latest ds
                    if (oneDirectionLol == 1) { // up
                        currentSquare = new int[]{decisionSquares.get(indexLast).get(0) - 1,
                                decisionSquares.get(indexLast).get(1)};
                    } else if (oneDirectionLol == 2) { // right
                        currentSquare = new int[]{decisionSquares.get(indexLast).get(0),
                                decisionSquares.get(indexLast).get(1) + 1};
                    } else if (oneDirectionLol == 3) { // down
                        currentSquare = new int[]{decisionSquares.get(indexLast).get(0) + 1,
                                decisionSquares.get(indexLast).get(1)};
                    } else { // left
                        currentSquare = new int[]{decisionSquares.get(indexLast).get(0),
                                decisionSquares.get(indexLast).get(1) - 1};
                    }
                }

                ///////////////////////mostRecentDesSqu code chunk was here
                // moved cuz our break block was kicking us out too early


                // here we fix gold after going back to the most recent DS
                // first we need to remove the bad coordinates
                if (!reachedEnd) {
                    int removeThisMany = 0; // index of current DS in gold // bad name
                    for (int i = 0; i < gold.size(); i++) { // basically just to find how long that dead end path was
                        if (previousSquare[0] == gold.get(i)[0] && previousSquare[1] == gold.get(i)[1]) { // previous
                            removeThisMany = i; // this means that we need to remove everything in gold after this index
                        }
                    }
                    int numTimes = gold.size() - removeThisMany - 1; // # of times to run the remove loop
                    for (int i = 0; i < numTimes; i++) { // runs correct amount of times
                        gold.remove(removeThisMany + 1); // and removes them all from the index after DS
                    }

                    //gold.add(currentSquare); // I think this should be here. actually i don't
                    // unless i just removed the ds, then I could add it back using previousSquare
                }




                // Everything below here is for after we have found the endpoint for the first time

                //we have reached the endpoint, and now we are dealing with optimizer and replacing gold elements
                if (reachedEnd) {

                    boolean marker = false;
                    if (Arrays.equals(placeHolder, maze.getEnd())) { // came from the end

                        if (first < 900000) { // first time finding end

                            for (int i = 0; i < gold.size(); i++) { // to find the index of the current ds in gold
                                if (previousSquare[0] == gold.get(i)[0] && previousSquare[1] == gold.get(i)[1]) {
                                    disIndex = i;
                                }
                            }
                            best = gold.size() - disIndex - 1; // best is now # of steps from ds to the endpoint
                            first = 900001;
                        } else {

                            if (optimizer.size() < best) { // check if optimizer.size is less than best
                                // if it is then adjust gold because we found a better route
                                //removing longer path
                                int t = gold.size();
                                for (int i = disIndex + 1; i < t; i++) { // removes elements after the ds
                                    // (disIndex is first set above and then reset each time, below)
                                    gold.remove(disIndex + 1); // this is correct
                                }
                                //adding shorter path
                                gold.addAll(optimizer); // intellij shortcut
                            }

                            // now set best for the next time we hit the endpoint
                            for (int i = 0; i < gold.size(); i++) { // to find the index of the ds
                                if (previousSquare[0] == gold.get(i)[0] && previousSquare[1] == gold.get(i)[1]) {
                                    disIndex = i;
                                }
                            }
                            best = gold.size() - disIndex - 1; // best is now # of steps from ds to the endpoint

                            // and reset optimizer
                            optimizer = new ArrayList<>();
                        }
                    } else { // we were at a dead-end

                        // if we've seen this ds before finding END, the first time, then we will execute this once
                        for (int j = 0; j < copyDecisionSquares.size(); j++) {
                            if (previousSquare[0] == copyDecisionSquares.get(j).get(0) &&
                                    previousSquare[1] == copyDecisionSquares.get(j).get(1)) {
                                // changed to previousSquare cuz now we are after and location is one ahead

                                //reset int best
                                for (int i = 0; i < gold.size(); i++) { // to find the index of the ds
                                    if (previousSquare[0] == gold.get(i)[0] && previousSquare[1] == gold.get(i)[1]) {
                                        disIndex = i;
                                    }
                                }
                                best = gold.size() - disIndex - 1; // best is now # of steps from ds to the endpoint

                                // and reset optimizer
                                optimizer = new ArrayList<>();

                                marker = true; // so this other block doesn't run
                            }
                        }
                        if (!marker) { // if it's a new DS
                            // fix optimizer just like you do with gold (prolly copy, pase, fix)

                            int removeThisMany = 0; // index of current DS in gold
                            int numTimes = 0; // number of times to
                            for (int i = 0; i < optimizer.size(); i++) { // basically just to find length of da dead end
                                if (previousSquare[0] == optimizer.get(i)[0] &&
                                        previousSquare[1] == optimizer.get(i)[1]) {
                                    removeThisMany = i; // means we need to remove everything in opt after this index
                                }
                            }

                            numTimes = optimizer.size() - removeThisMany - 1;
                            for (int i = 0; i < numTimes; i++) { // runs correct amount of times
                                optimizer.remove(removeThisMany + 1); // removes them all from the index after DS
                            }
                        }
                    }
                    //optimizer.add(currentSquare); // right??? yes, wait idts
                }
                if (reachedEnd && decisionSquares.size() == 0) {
                    break;
                }

                // and we have used that move index, so we need to remove it
                ArrayList<Integer> mostRecentDesSqu = decisionSquares.get(indexLast);
                mostRecentDesSqu.remove(2);
                if (mostRecentDesSqu.size() >= 3) { // if that DS still has an unchecked path
                    decisionSquares.remove(indexLast); // removing the last index
                    decisionSquares.add(mostRecentDesSqu); // but then adding back the updated copy
                } else { // meaning that the decision point only had one other path to check and were done now
                    decisionSquares.remove(indexLast); // we can just remove it from the list of squares left to check
                }

            } else if (disSquare.size() == 3) { // there is only one movement option

                if (!reachedEnd) { //used to have these below the square change, but idt that's right
                    gold.add(currentSquare);
                }
                if (reachedEnd) {
                    optimizer.add(currentSquare);
                }

                if (direction == 1) {
                    previousSquare = currentSquare;
                    currentSquare = upMove;
                } else if (direction == 2) {
                    previousSquare = currentSquare;
                    currentSquare = rightMove;
                } else if (direction == 3) {
                    previousSquare = currentSquare;
                    currentSquare = downMove;
                } else {
                    previousSquare = currentSquare;
                    currentSquare = leftMove;
                }

                //disSquare.remove(2); // removes the move element from the arraylist // is this irrelevant?
            } else if (disSquare.size() >= 4) { // there is more than one option (we are on a Decision square)

                if (!reachedEnd) {
                    gold.add(currentSquare);
                }
                if (reachedEnd) {
                    optimizer.add(currentSquare);
                }

                if (direction == 1) {
                    previousSquare = currentSquare;
                    currentSquare = upMove;
                } else if (direction == 2) {
                    previousSquare = currentSquare;
                    currentSquare = rightMove;
                } else if (direction == 3) {
                    previousSquare = currentSquare;
                    currentSquare = downMove;
                } else {
                    previousSquare = currentSquare;
                    currentSquare = leftMove;
                }
                disSquare.remove(2); // removes the direction that was just used, from its arraylist

                if (dsArchive.isEmpty()) {
                    dsArchive.add(disSquare);
                    decisionSquares.add(disSquare);
                } else { // to make sure we haven't seen this DS before
                    for (int i = 0; i < dsArchive.size(); i++) {
                        if (disSquare.get(0) == dsArchive.get(i).get(0) &&
                                disSquare.get(1) == dsArchive.get(i).get(1)) {
                            seenBefore = true;
                        }
                    }
                    if (!seenBefore) { // then we can add the DS cuz it's new
                        dsArchive.add(disSquare);
                        decisionSquares.add(disSquare);
                    }
                    seenBefore = false;
                }

            }
            if (Arrays.equals(currentSquare, maze.getEnd())) { // do I need this at the start?
                reachedEnd = true;
                if (bs == 0) {
                    copyDecisionSquares.addAll(decisionSquares);
                    //copyDecisionSquares = decisionSquares;
                    bs++;
                    gold.add(currentSquare); //cuz the reachedEnd makes line 194 not work
                }
            }
            first++;

            for (int i = 0; i < dsArchive.size(); i++) {
                if (currentSquare[0] == dsArchive.get(i).get(0) && currentSquare[1] == dsArchive.get(i).get(1)) {
                    hailMary++;
                }
            }
            if (hailMary > 80000) {
                break;
                // this is the last thing I can do, rn it will just go in circles
            }
        }

        int[][] p = gold.toArray(new int[gold.size()][]); // im ngl idk if this is getting it
        maze.setPath(p);
    }

    public ArrayList<Integer> makeArrayList(int[] square, int[] previousSquare) {
        ArrayList<Integer> retThis = new ArrayList<>();
        retThis.add(square[0]);
        retThis.add(square[1]);
        char aboveBox = 0;
        char rightBox = 0;
        char belowBox = 0;
        char leftBox = 0;
        int[] upMove = new int[0];
        int[] rightMove = new int[0];
        int[] downMove = new int[0];
        int[] leftMove = new int[0];
        int currentRow = square[0];
        int currentCol = square[1];
        String cantHaveEmptyBlock = null;

        try {
            leftBox = maze.getGrid()[currentRow][currentCol - 1];
            leftMove = new int[]{currentRow, currentCol - 1};
        } catch (Exception e) {
            cantHaveEmptyBlock += "k";
        }
        try {
            rightBox = maze.getGrid()[currentRow][currentCol + 1];
            rightMove = new int[]{currentRow, currentCol + 1};
        } catch (Exception e) {
            cantHaveEmptyBlock += "k";
        }
        try {
            aboveBox = maze.getGrid()[currentRow - 1][currentCol];
            upMove = new int[]{currentRow - 1, currentCol};
        } catch (Exception e) {
            cantHaveEmptyBlock += "k";
        }
        try {
            belowBox = maze.getGrid()[currentRow + 1][currentCol];
            downMove = new int[]{currentRow + 1, currentCol};
        } catch (Exception e) {
            cantHaveEmptyBlock += "k";
        }
        // try catches make it so that I don't have to worry about edges and corners
        try {
            if (aboveBox == 'P' && (previousSquare == null || !Arrays.equals(previousSquare, upMove))) { // above
                retThis.add(1);
            }
        } catch (Exception e) {
            cantHaveEmptyBlock += "k";
        }
        try {
            if (rightBox == 'P' && (previousSquare == null || !Arrays.equals(previousSquare, rightMove))) { // right
                retThis.add(2);
            }
        } catch (Exception e) {
            cantHaveEmptyBlock += "k";
        }
        try {
            if (belowBox == 'P' && (previousSquare == null || !Arrays.equals(previousSquare, downMove))) { // below
                retThis.add(3);
            }
        } catch (Exception e) {
            cantHaveEmptyBlock += "k";
        }
        try {
            if (leftBox == 'P' && (previousSquare == null || !Arrays.equals(previousSquare, leftMove))) { // left
                retThis.add(4);
            }
        } catch (Exception e) {
            cantHaveEmptyBlock += "k";
        }
        return retThis;
    }

    public void writeSolution(String filename) {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(filename));
            bw.write(maze.pathString());
            bw.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}



/*

    this is me trying to make a working step counter that will update to a shorter path if it finds one
    long story short I did make it a lot better, this was the hardest part of the whole thing,

    if (!Arrays.equals(placeHolder, maze.getEnd())) { // deals with coming from a dead-end

                        // then this for-loop basically checks to see if we have been to the DS before because if we
                        // havent then we dont want to reset optimizer and best
                        // instead we want to
                        for (int i = 0; i < copyDecisionSquares.size(); i++) {
                            if (previousSquare[0] == copyDecisionSquares.get(i).get(0) && previousSquare[1]
                             == copyDecisionSquares.get(i).get(1)) {
                             // changed to previousSquare in this because now we are after we
                             have now changed location to be one ahead

                            }
                        }

                        //then firstly reset optimizer to be an empty arraylist
                        //and set best to the number of elements in gold from this ds point to the exit

                    } else { // deals with coming from the end Point

                        if (best > 0) { // this is only needed cuz of the first time we come from the endpoint
                            // then we need to check if optimizer length is shorter than best and if it is swap

                        } else { // first timer. lets do what we do for dead ends in here

                        }


                    }
 */
