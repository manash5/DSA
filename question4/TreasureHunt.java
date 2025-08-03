package question4; 
import java.util.*;

/**
 * Treasure Hunt Game Simulation - Determines the winner of a mouse vs cat game
 * played on an undirected graph with a treasure node.
 * 
 * Game Rules:
 * - Mouse starts at node 1, moves first
 * - Cat starts at node 2, cannot move to treasure (node 0)
 * - Game ends when:
 *   1. Mouse reaches treasure → Mouse wins (1)
 *   2. Cat catches mouse → Cat wins (2)
 *   3. Position repeats → Draw (0)
 */
public class TreasureHunt {
    // Game outcome constants
    private static final int DRAW = 0;
    private static final int MOUSE_WIN = 1;
    private static final int CAT_WIN = 2;

    /**
     * Main game analysis with topological propagation (optimal approach).
     * 
     * @param graph Adjacency list representation of the game board
     * @return 0 (Draw), 1 (Mouse wins), or 2 (Cat wins)
     */
    public int analyzeGame(int[][] graph) {
        int n = graph.length;
        
        // outcome[mouse][cat][turn] stores game result for each state
        int[][][] outcome = new int[n][n][2];
        
        // degree[mouse][cat][turn] tracks remaining unprocessed moves
        int[][][] degree = new int[n][n][2];
        
        // Initialize degree arrays
        for (int m = 0; m < n; m++) {
            for (int c = 0; c < n; c++) {
                degree[m][c][0] = graph[m].length; // Mouse moves
                degree[m][c][1] = graph[c].length; // Cat moves
                for (int neighbor : graph[c]) {
                    if (neighbor == 0) {
                        degree[m][c][1]--; // Cat cannot move to treasure
                        break;
                    }
                }
            }
        }
        
        Queue<int[]> queue = new LinkedList<>();
        
        // Initialize terminal states
        for (int c = 1; c < n; c++) {
            for (int turn = 0; turn < 2; turn++) {
                outcome[0][c][turn] = MOUSE_WIN; // Mouse reaches treasure
                queue.offer(new int[]{0, c, turn, MOUSE_WIN});
            }
        }
        for (int pos = 1; pos < n; pos++) {
            for (int turn = 0; turn < 2; turn++) {
                outcome[pos][pos][turn] = CAT_WIN; // Cat catches mouse
                queue.offer(new int[]{pos, pos, turn, CAT_WIN});
            }
        }
        
        // Propagate results backwards
        while (!queue.isEmpty()) {
            int[] state = queue.poll();
            int m = state[0], c = state[1], turn = state[2], result = state[3];
            
            if (turn == 1) { // Previous was mouse's turn
                for (int prevMouse : graph[m]) {
                    if (outcome[prevMouse][c][0] != DRAW) continue;
                    if (result == MOUSE_WIN) {
                        outcome[prevMouse][c][0] = MOUSE_WIN;
                        queue.offer(new int[]{prevMouse, c, 0, MOUSE_WIN});
                    } else if (--degree[prevMouse][c][0] == 0) {
                        outcome[prevMouse][c][0] = CAT_WIN;
                        queue.offer(new int[]{prevMouse, c, 0, CAT_WIN});
                    }
                }
            } else { // Previous was cat's turn
                for (int prevCat : graph[c]) {
                    if (prevCat == 0) continue;
                    if (outcome[m][prevCat][1] != DRAW) continue;
                    if (result == CAT_WIN) {
                        outcome[m][prevCat][1] = CAT_WIN;
                        queue.offer(new int[]{m, prevCat, 1, CAT_WIN});
                    } else if (--degree[m][prevCat][1] == 0) {
                        outcome[m][prevCat][1] = MOUSE_WIN;
                        queue.offer(new int[]{m, prevCat, 1, MOUSE_WIN});
                    }
                }
            }
        }
        
        return outcome[1][2][0]; // Initial state result
    }

    /**
     * Simulates the first few moves of the game for visualization
     */
    public void simulateGame(int[][] graph, int maxDepth) {
        System.out.println("\n=== Game Simulation (First few moves) ===");
        simulateMoves(graph, 1, 2, 0, new HashSet<>(), maxDepth, 1);
    }

    private void simulateMoves(int[][] graph, int mouse, int cat, int turn, 
                             Set<String> visited, int maxDepth, int depth) {
        if (depth > maxDepth) return;
        
        String stateKey = mouse + "," + cat + "," + turn;
        String indent = "  ".repeat(depth - 1);
        
        System.out.println(indent + "Turn " + depth + ": " + 
                         (turn == 0 ? "Mouse" : "Cat") + 
                         " | Mouse at " + mouse + ", Cat at " + cat);
        
        // Check termination conditions
        if (mouse == 0) {
            System.out.println(indent + "→ Mouse wins!");
            return;
        }
        if (mouse == cat) {
            System.out.println(indent + "→ Cat wins!");
            return;
        }
        if (visited.contains(stateKey)) {
            System.out.println(indent + "→ Cycle detected - Draw!");
            return;
        }
        
        visited.add(stateKey);
        
        if (turn == 0) { // Mouse's turn
            System.out.println(indent + "Mouse options: " + Arrays.toString(graph[mouse]));
            for (int nextMouse : graph[mouse]) {
                simulateMoves(graph, nextMouse, cat, 1, new HashSet<>(visited), maxDepth, depth + 1);
                break; // Only show first move for brevity
            }
        } else { // Cat's turn
            List<Integer> validMoves = new ArrayList<>();
            for (int nextCat : graph[cat]) {
                if (nextCat != 0) validMoves.add(nextCat);
            }
            System.out.println(indent + "Cat options: " + validMoves);
            if (!validMoves.isEmpty()) {
                simulateMoves(graph, mouse, validMoves.get(0), 0, new HashSet<>(visited), maxDepth, depth + 1);
            }
        }
    }

    public static void main(String[] args) {
        int[][] graph = {
            {2, 5},    // Node 0 (treasure)
            {3},       // Node 1 (mouse start)
            {0, 4, 5}, // Node 2 (cat start)
            {1, 4, 5}, // Node 3
            {2, 3},    // Node 4
            {0, 2, 3}  // Node 5
        };
        
        TreasureHunt game = new TreasureHunt();
        
        System.out.println("=== Treasure Hunt Game Analysis ===");
        int result = game.analyzeGame(graph);
        System.out.println("Result (Optimal): " + result);
        
        // Interpret the result
        switch (result) {
            case MOUSE_WIN:
                System.out.println("→ Mouse wins with optimal play");
                break;
            case CAT_WIN:
                System.out.println("→ Cat wins with optimal play");
                break;
            default:
                System.out.println("→ Draw: Neither player can force a win with optimal play");
        }
        
        // Run simulation
        game.simulateGame(graph, 5); // Show first 5 moves
        
        System.out.println("\nFinal Answer: " + result);
    }
}