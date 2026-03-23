import javax.swing.plaf.synth.SynthOptionPaneUI;
import java.util.*;

public class GridWorld {
    int n;
    char[][] start;
    char[][] goal;
    Node root;
    int nodesChecked;
    int nodesExpanded;
    String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    public GridWorld(int n) {
        this.n = n;
        start = getStartState1();
        //goal = new char[][]{{'-', '-', '-', '-'}, {'-', 'A', '-', '-'}, {'-', 'B', '-', '-'}, {'-', 'C', '-', '-'}};
        root = new Node(null, null);
        nodesChecked = 0;
    }

    public static void main(String[] args) throws InterruptedException {
        GridWorld world = new GridWorld(3);
        System.out.println("START STATE:");
        System.out.println(world.root.toString());

//        int sum = 0;
//        for (int i = 0; i < 400; i++) {
//            world.depthFirstSearch();
//            sum += world.nodesChecked;
//        }
//        System.out.println("Average time complexity of DFS: " + sum / 400);

        //System.out.println(world.costEstimate(world.root.getState(), world.getGoalState()));
        //world.depthFirstSearch();
        //world.breadthFirstSearch();
        world.iterativeDeepeningSearch();
        //world.heuristicSearch();
    }

    char[][] depthFirstSearch() {

        nodesChecked = 0;
        if (goalReached(root.getState())) return root.getState();
        Direction dir = getValidMoves(root).get((new Random()).nextInt(getValidMoves(root).size()));
        Node newNode = new Node(root, dir);

        System.out.println("Step " + nodesChecked + ": Agent goes " + newNode.getAction());
        System.out.println(newNode.toString());
        nodesChecked++;

        while (true) {
            if (goalReached(newNode.getState())) {
                System.out.println("\n.\n.\n.");
                int p = 5;
                for (Node ln : newNode.getLastMoves(5)) {
                    System.out.println("Step " + (nodesChecked - p) + ":Agent goes " + ln.getAction());
                    System.out.println(ln.toString());
                    p--; //I use that because my method for recalling the last 5 steps isn't perfect :(
                }//however the numbers are correct
                System.out.println("FINAL STATE:\nSteps/depth - " + nodesChecked);
                System.out.println(newNode.toString());
                return newNode.getState();
            }
            dir = getValidMoves(newNode).get((new Random()).nextInt(getValidMoves(newNode).size()));
            newNode = new Node(newNode, dir);
            if (nodesChecked < 6) {
                System.out.println("Step " + nodesChecked + ": Agent goes " + newNode.getAction());
                System.out.println(newNode.toString());
            }
            nodesChecked++;
        }
    }

    char[][] breadthFirstSearch() {
        nodesChecked = 0;
        if (goalReached(root.getState())) return root.getState();
        Queue<Node> frontier = new LinkedList<>();
        frontier.add(root);
        while (!frontier.isEmpty()) {
            if (nodesChecked < 6)
                System.out.println("\nStep " + nodesChecked + ":\nNodes in fringe before expanding a node: " + frontier.size());
            Node currNode = frontier.poll();
            if (nodesChecked < 6)
                System.out.println("Nodes in fringe after expanding the a node: " + frontier.size() + "\nNodes queued for fringe: " + getValidMoves(currNode).size());
            if (goalReached(currNode.getState())) {
                System.out.println("FINAL STATE:\n" + currNode.toString());
                System.out.println("Depth - " + currNode.getDepth());
                System.out.println("Nodes - " + nodesChecked);
                System.out.println("Path  - " + currNode.getPath());
                System.out.println("Fringe leftovers - " + frontier.size());
                return currNode.getState();
            }
            nodesChecked++;

            for (Direction dir : getValidMoves(currNode)) {
                Node child = new Node(currNode, dir);
                frontier.add(child);
            }
        }
        System.out.println("Failure...");
        return null;
    }

    char[][] iterativeDeepeningSearch() {
        nodesChecked = 0;
        nodesExpanded=0;
        int depth = 0;
        while (true) {
            Node found = depthLimitedSearch(root, depth);
            if (found != null) {
                System.out.println(".\n.\n.\nFINAL STATE:\n" + found.toString());
                System.out.println("Depth - " + found.getDepth());
                System.out.println("Nodes visited - " + nodesChecked);
                System.out.println("Nodes expanded - " + nodesExpanded);
                System.out.println("Path - " + found.getPath());
                return found.getState();
            }
            System.out.println("Depth - " + depth);
            depth++;
            System.out.println("Nodes visited - " + nodesChecked);
            System.out.println("Nodes expanded - " + nodesExpanded);
        }
    }

    Node depthLimitedSearch(Node node, int limit) {
        if (limit == 0 && goalReached(node.getState())) {
            return node;
        }
        if (limit > 0) {
            ArrayList<Direction> validMoves = getValidMoves(node);
            nodesExpanded++;
            for (Direction dir : validMoves) {
                Node child = new Node(node, dir);
                Node found = depthLimitedSearch(child, limit - 1);
                nodesChecked++;
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    char[][] heuristicSearch() {
        nodesChecked = 0;
        Node node = recursiveBestFirstSearch(new Node(getStartState(), 0), (int) Double.POSITIVE_INFINITY);
        if (node.getState() != null) return node.getState();
        System.out.println("Fail");
        return null;
    }

    Node recursiveBestFirstSearch(Node node, int costLimit) {
        if (goalReached(node.getState())) {
            System.out.println("FINAL STATE: ");
            System.out.println(node.toString());
            return node;
        }
        ArrayList<Node> successors = new ArrayList<>();
        for (Direction dir : getValidMoves(node)) {
            Node child = new Node(node, dir);
            successors.add(child);
        }
        if (successors.isEmpty()) return new Node(null, (int) Double.POSITIVE_INFINITY);
        nodesChecked++;
        for (Node kid : successors) {
            kid.setCost(Math.max(kid.getDepth() - 1 + costEstimate(kid.getState(), getGoalState()), node.getCost()));
        }
        while (!successors.isEmpty()) {
            ArrayList<Node> orderedNodes = new ArrayList<>(successors);
            orderedNodes.sort(Comparator.comparingInt(Node::getCost));
            Node best = orderedNodes.remove(0);
            if (best.getCost() > costLimit) {
                return new Node(null, best.getCost());
            }
            Node alternative = orderedNodes.remove(1);
            best.setCost(recursiveBestFirstSearch(best, Math.min(costLimit, alternative.getCost())).getCost());

            Node result = recursiveBestFirstSearch(best, Math.min(costLimit, alternative.getCost()));

            if (result != null && result.getState() != null) return result;
        }
        return null;
    }

    char[][] heuristicSearch1() {
        nodesChecked = 0;
        List<Node> fringe = new LinkedList<>();
        fringe.add(root);
        do {
            fringe.sort(Comparator.comparingInt(Node::getCost));
            Node node = fringe.remove(0);
            nodesChecked++;
            System.out.println(getValidMoves(node));
            System.out.println(nodesChecked);
            System.out.println(node.toString());
            if (goalReached(node.getState())) return node.getState();
            else {
                ArrayList<Node> successors = new ArrayList<>();
                for (Direction dir : getValidMoves(node)) successors.add(new Node(node, dir));
                fringe.addAll(successors);
            }
        } while (!fringe.isEmpty());
        System.out.println("Fail");
        return null;
    }


    int costEstimate(char[][] startState, char[][] endState) {
        int sum = 0;
        int boost = 1;
        for (int i = 0; i < n - 1; i++) {
            sum += manhattanDistance(startState, endState, alphabet.charAt(i));
            if(manhattanDistance(startState, endState, alphabet.charAt(i))==0) boost++;
        }
        return sum*boost;
    }

    int manhattanDistance(char[][] startState, char[][] endState, char ch) {
        int x0 = findChar(ch, startState)[0];
        int x1 = findChar(ch, endState)[0];
        int y0 = findChar(ch, startState)[1];
        int y1 = findChar(ch, endState)[1];
        return Math.abs(x0 - x1 + Math.abs(y0 - y1));
    }

    int[] findChar(char ch, char[][] matrix) {
        int[] temp = new int[2];
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                if (matrix[x][y] == ch) {
                    temp[0] = x;
                    temp[1] = y;
                    return temp;
                }
            }
        }
        return temp;
    }

    char[][] getStartState() {

        char[][] tiles = new char[n][n];
        for (int x = 0; x < n; x++) {
            for (int y = 0; y < n; y++)
                tiles[x][y] = '-';
        }
        for (int i = 0; i <= n - 1; i++) {
            tiles[n - 1][i] = alphabet.charAt(i);
        }
        tiles[n - 1][n - 1] = '@';
        return tiles;
    }

    private char[][] getGoalState() {
        char[][] goalState = new char[n][n];
        int towerX = (int) Math.floor(((n + 1) / 2) - 1);

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                goalState[i][j] = '-';
            }
        }

        char x = 'A';

        for (int i = 0; i < n - 1; i++) {
            goalState[i + 1][towerX] = (char) (x + i);
        }

        return goalState;
    }

    char[][] getStartState1() {
        return new char[][]{ {'-', '-', 'A'},
                             {'B', '-', '-'},
                             {'-', '@', '-'}};
    }

    private char[][] getInitialState1() {
        char[][] initialState = new char[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                initialState[i][j] = '-';
            }
        }

        initialState[0][0] = 'A';
        initialState[1][1] = 'B';
        initialState[2][1] = 'C';
        initialState[3][0] = '@';

        return initialState;
    }

    private boolean getGoalState1(char[][] state) {
        return state[1][0] == 'A' && state[1][1] == 'B' && state[1][2] == 'C';
    }

    ArrayList<Direction> getValidMoves(Node currNode) {
        ArrayList<Direction> validMoves = new ArrayList<>();
            if (currNode.getY() > 0 /*&& !(currNode.getAction() == Direction.RIGHT)*/) validMoves.add(Direction.LEFT);
            if (currNode.getY() < n - 1 /*&& !(currNode.getAction() == Direction.LEFT)*/)
                validMoves.add(Direction.RIGHT);
            if (currNode.getX() > 0 /*&& !(currNode.getAction() == Direction.DOWN)*/) validMoves.add(Direction.UP);
            if (currNode.getX() < n - 1 /*&& !(currNode.getAction() == Direction.UP)*/) validMoves.add(Direction.DOWN);

        //System.out.println(validMoves.toString());
        return validMoves;
    }

    ArrayList<Direction> getValidMovesBetter(Node currNode) {
        ArrayList<Direction> validMoves = new ArrayList<>();
        if (currNode.getAction() == null) {
            validMoves.add(Direction.UP);
            validMoves.add(Direction.LEFT);
        } else {
            if (currNode.getY() > 0 && !(currNode.getAction() == Direction.RIGHT)) validMoves.add(Direction.LEFT);
            if (currNode.getY() < n - 1 && !(currNode.getAction() == Direction.LEFT))
                validMoves.add(Direction.RIGHT);
            if (currNode.getX() > 0 && !(currNode.getAction() == Direction.DOWN)) validMoves.add(Direction.UP);
            if (currNode.getX() < n - 1 && !(currNode.getAction() == Direction.UP)) validMoves.add(Direction.DOWN);
        }
        //System.out.println(validMoves.toString());
        return validMoves;
    }

    char[][] moveAgent(Direction d, Node node) {
        char[][] state = new char[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                state[i][j] = node.getState()[i][j];
            }
        }
        int x = node.getX();
        int y = node.getY();
        switch (d) {
            case UP:
                if (x > 0) {
                    state[x][y] = state[x - 1][y];
                    state[x - 1][y] = '@';
                }
                break;
            case DOWN://
                if (x < n - 1) {
                    state[x][y] = state[x + 1][y];
                    state[x + 1][y] = '@';
                }
                break;
            case LEFT://
                if (y > 0) {
                    state[x][y] = state[x][y - 1];
                    state[x][y - 1] = '@';
                }
                break;
            case RIGHT://
                if (y < n - 1) {
                    state[x][y] = state[x][y + 1];
                    state[x][y + 1] = '@';
                }
                break;
        }
        return state;
    }

    //TODO Marty
    private boolean goalReached(char[][] state) {
        char x = 'A';
        int towerY = (int) Math.floor(((n + 1) / 2) - 1);
        boolean isGoalState = false;

        if (state[1][towerY] == x) {
            for (int i = 0; i < n - 1; i++) {
                if (state[1 + i][towerY] != x + i) {
                    isGoalState = false;
                    break;
                } else {
                    isGoalState = true;
                }
            }
        }
        return isGoalState;
        //return getGoalState1(state);
    }
//
//    public static <T extends Enum<?>> T randomEnum(Class<T> clazz) {
//        int x = new Random().nextInt(clazz.getEnumConstants().length);
//        return clazz.getEnumConstants()[x];
//    }

    public class Node {
        //state parent action and depth

        char[][] state;
        Node parent;
        Direction action;
        int depth;
        int cost;

        public Node(Node parent, Direction action) {
            this.parent = parent;
            this.action = action;
            if (parent != null) {
                this.state = moveAgent(action, parent);
                this.depth = parent.getDepth() + 1;
                this.cost = depth;
            } else {
                state = start;
                depth = 0;
                cost = 0;
            }
        }

        public Node(char[][] state, int depth) {
            this.state = state;
            this.depth = depth;
        }

        public char[][] getState() {
            return state;
        }

        public Node getParent() {
            return parent;
        }

        public Direction getAction() {
            return action;
        }

        public int getDepth() {
            return depth;
        }

        int[] findAgent() {
            int[] temp = new int[2];
            for (int x = 0; x < n; x++) {
                for (int y = 0; y < n; y++) {
                    if (state[x][y] == '@') {
                        temp[0] = x;
                        temp[1] = y;
                        return temp;
                    }
                }
            }
            return temp;
        }

        public int getX() {
            return findAgent()[0];
        }

        public int getY() {
            return findAgent()[1];
        }

        Stack<Direction> getPath() {
            Stack<Direction> path = new Stack<>();
            if (getAction() != null) {
                path = getParent().getPath();
                path.push(getAction());
            }
            return path;
        }

        Stack<Node> getLastMoves(int i) {
            Stack<Node> moves = new Stack<>();
            if (getAction() != null && moves.size() < 6 && i > 0) {
                moves = getParent().getLastMoves(i - 1);
                moves.push(getParent());
            }
            return moves;
        }

        public int getCost() {
            return cost;
        }

        public void setCost(int cost) {
            this.cost = cost;
        }

        @Override
        public String toString() {
            return Arrays.deepToString(state).replace("], ", "]\n").replace("[[", "[").replace("]]", "]").replace(",", " , ").replace("[", "[ ").replace("]", " ]") + "\n";
        }
    }
}
