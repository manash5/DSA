package question5; 
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.Timer; 

/**
 * Maze Solver Application
 * 
 * This application generates random mazes and provides two algorithms (DFS and BFS)
 * to solve them. The user can set start/end points, visualize the solving process,
 * and see performance statistics.
 * 
 * Features:
 * - Maze generation using recursive backtracking
 * - Graph representation of the maze (adjacency list)
 * - DFS solving using a stack
 * - BFS solving using a queue
 * - Animated solving process
 * - Real-time performance statistics
 * - Interactive start/end point setting
 * - Brown color scheme as requested
 * 
 * Data Structures:
 * - Graph: Adjacency list for maze representation
 * - Stack: Used for DFS implementation
 * - Queue: Used for BFS implementation
 * - 2D Array: Grid-based maze representation
 * 
 * @author Your Name
 * @version 1.0
 */
public class MazeSolverApp extends JFrame {
    // MAZE CONFIGURATION
    private static final int MAZE_SIZE = 25;        // Dimensions of the maze (25x25 cells)
    private static final int CELL_SIZE = 20;         // Pixel size of each cell
    
    // COLOR SCHEME - BROWN THEME AS REQUESTED
    private static final Color DARK_BROWN = new Color(101, 67, 33);    // Walls
    private static final Color LIGHT_BROWN = new Color(210, 180, 140); // Paths
    private static final Color START_COLOR = new Color(46, 139, 87);   // Start (SeaGreen)
    private static final Color END_COLOR = new Color(220, 20, 60);     // End (Crimson)
    private static final Color VISITED_COLOR = new Color(255, 153, 51); // Visited (Orange)
    private static final Color SOLUTION_COLOR = new Color(120, 77, 255); // Solution (Purple)
    private static final Color EXPLORING_COLOR = new Color(0, 200, 200); // Exploring (Teal)
    private static final Color GRID_LINE_COLOR = new Color(150, 75, 0);  // Grid lines
    private static final Color BUTTON_BG = new Color(240, 240, 240);     // Button background
    private static final Color BUTTON_FG = new Color(30, 30, 30);        // Button text color
    
    // CELL TYPE IDENTIFIERS
    private static final int WALL = 0;       // Non-walkable cell
    private static final int PATH = 1;        // Walkable cell
    private static final int START = 2;       // Starting point
    private static final int END = 3;         // Ending point
    private static final int VISITED = 4;     // Cell visited during solving
    private static final int SOLUTION = 5;    // Cell in solution path
    private static final int EXPLORING = 6;   // Cell currently being explored
    
    // APPLICATION STATE
    private int[][] maze;                     // 2D array representing the maze grid
    private Map<Point, List<Point>> graph;   // Graph representation (adjacency list)
    private Point startPoint;                 // Starting position in maze
    private Point endPoint;                   // Ending position in maze
    private boolean isSettingStart = false;   // Flag for setting start point
    private boolean isSettingEnd = false;     // Flag for setting end point
    private int steps = 0;                    // Steps taken during solving
    private long startTime;                   // Timer start for performance measurement
    
    // UI COMPONENTS
    private JPanel mazePanel;                // Panel for drawing the maze
    private JLabel statusLabel;               // Label for status messages
    private JLabel statsLabel;                // Label for performance statistics
    private Timer animationTimer;             // Timer for solving animation

    /**
     * Constructor - Initializes the maze solver application
     */
    public MazeSolverApp() {
        setTitle("Maze Solver - DFS & BFS Algorithms");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setSize(800, 650);  // Optimal window size for maze display
        
        // Initialize UI components
        initializeUI();
        
        // Generate the initial maze
        generateNewMaze();
        
        // Center the window on screen
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    /**
     * Initializes the user interface components
     */
    private void initializeUI() {
        // ===================== CONTROL PANEL =====================
        // Panel for buttons at the top of the window - using GridLayout to ensure all buttons fit
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 10));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        controlPanel.setBackground(BUTTON_BG);
        
        // Create buttons with consistent styling - shorter text for better fit
        controlPanel.add(createButton("New Maze", () -> generateNewMaze()));
        controlPanel.add(createButton("Set Start", () -> {
            isSettingStart = true;
            isSettingEnd = false;
            statusLabel.setText("Click on a cell to set START point");
        }));
        controlPanel.add(createButton("Set End", () -> {
            isSettingEnd = true;
            isSettingStart = false;
            statusLabel.setText("Click on a cell to set END point");
        }));
        controlPanel.add(createButton("DFS Solve", () -> solveMaze(true)));
        controlPanel.add(createButton("BFS Solve", () -> solveMaze(false)));
        
        // Create "Clear Path" button with enhanced visibility
        JButton clearButton = createButton("Clear Path", () -> clearSolution());
        clearButton.setForeground(Color.RED);  // Make text red for better visibility
        controlPanel.add(clearButton);
        
        // ===================== MAZE PANEL =====================
        // Panel for displaying the maze
        mazePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawMaze(g);
            }
        };
        mazePanel.setPreferredSize(new Dimension(MAZE_SIZE * CELL_SIZE, MAZE_SIZE * CELL_SIZE));
        mazePanel.setBackground(new Color(80, 80, 85));
        mazePanel.addMouseListener(new MazeMouseListener());
        
        // ===================== STATUS PANEL =====================
        // Panel for displaying status messages and statistics
        JPanel statusPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        statusPanel.setBackground(BUTTON_BG);
        
        // Status label for messages
        statusLabel = new JLabel("Ready to generate a new maze");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statusLabel.setForeground(BUTTON_FG);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Stats label for performance metrics
        statsLabel = new JLabel("Path length: 0 | Visited cells: 0 | Time: 0ms");
        statsLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statsLabel.setForeground(BUTTON_FG.darker());
        statsLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        statusPanel.add(statusLabel);
        statusPanel.add(statsLabel);
        
        // ===================== LAYOUT COMPONENTS =====================
        add(controlPanel, BorderLayout.NORTH);
        add(mazePanel, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Creates a styled button with consistent appearance
     * 
     * @param text The button text
     * @param action The action to perform when clicked
     * @return The configured JButton
     */
    private JButton createButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 11));  // Slightly smaller font
        button.setForeground(BUTTON_FG);
        button.setBackground(BUTTON_BG);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)  // Reduced horizontal padding
        ));
        button.setPreferredSize(new Dimension(95, 35));  // Fixed size to ensure all buttons fit
        button.addActionListener(e -> action.run());
        return button;
    }
    
    /**
     * Generates a new random maze using recursive backtracking algorithm
     */
    private void generateNewMaze() {
        // Initialize maze as all walls
        maze = new int[MAZE_SIZE][MAZE_SIZE];
        for (int i = 0; i < MAZE_SIZE; i++) {
            Arrays.fill(maze[i], WALL);
        }
        
        // Initialize graph representation
        graph = new HashMap<>();
        
        // Generate paths using recursive backtracking
        generateMazeRecursive(1, 1);
        
        // Set default start and end points
        startPoint = new Point(1, 1);
        endPoint = new Point(MAZE_SIZE - 2, MAZE_SIZE - 2);
        maze[startPoint.x][startPoint.y] = START;
        maze[endPoint.x][endPoint.y] = END;
        
        // Build the graph representation of walkable paths
        buildGraph();
        
        // Update UI
        statusLabel.setText("New maze generated! Set start/end points and solve.");
        statsLabel.setText("Path length: 0 | Visited cells: 0 | Time: 0ms");
        mazePanel.repaint();
    }
    
    /**
     * Recursive backtracking algorithm for maze generation
     * 
     * @param x Current cell x-coordinate
     * @param y Current cell y-coordinate
     */
    private void generateMazeRecursive(int x, int y) {
        // Mark current cell as path
        maze[x][y] = PATH;
        
        // Define directions: up, right, down, left (each moves 2 cells)
        int[][] directions = {{0, 2}, {2, 0}, {0, -2}, {-2, 0}};
        
        // Shuffle directions for random maze generation
        List<int[]> dirList = Arrays.asList(directions);
        Collections.shuffle(dirList);
        
        for (int[] dir : dirList) {
            int newX = x + dir[0];
            int newY = y + dir[1];
            
            // Check if new position is valid and still a wall
            if (isValidCell(newX, newY) && maze[newX][newY] == WALL) {
                // Remove wall between current and new cell
                maze[x + dir[0]/2][y + dir[1]/2] = PATH;
                // Recursively generate from new cell
                generateMazeRecursive(newX, newY);
            }
        }
    }
    
    /**
     * Builds the graph representation of the maze (adjacency list)
     */
    private void buildGraph() {
        // Clear existing graph
        graph.clear();
        
        // Iterate through all cells in the maze
        for (int x = 0; x < MAZE_SIZE; x++) {
            for (int y = 0; y < MAZE_SIZE; y++) {
                // Only process walkable cells
                if (maze[x][y] != WALL) {
                    Point cell = new Point(x, y);
                    List<Point> neighbors = new ArrayList<>();
                    
                    // Check all four directions (up, right, down, left)
                    int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
                    for (int[] dir : directions) {
                        int newX = x + dir[0];
                        int newY = y + dir[1];
                        
                        // Add neighbor if it's a valid walkable cell
                        if (isValidCell(newX, newY) && maze[newX][newY] != WALL) {
                            neighbors.add(new Point(newX, newY));
                        }
                    }
                    
                    // Add cell and its neighbors to graph
                    graph.put(cell, neighbors);
                }
            }
        }
    }
    
    /**
     * Checks if a cell coordinate is within maze bounds
     * 
     * @param x X-coordinate of cell
     * @param y Y-coordinate of cell
     * @return True if cell is within bounds, false otherwise
     */
    private boolean isValidCell(int x, int y) {
        return x >= 0 && x < MAZE_SIZE && y >= 0 && y < MAZE_SIZE;
    }
    
    /**
     * Solves the maze using either DFS or BFS algorithm
     * 
     * @param useDFS True to use DFS, false to use BFS
     */
    private void solveMaze(boolean useDFS) {
        // Validate start and end points
        if (startPoint == null || endPoint == null) {
            statusLabel.setText("Please set both start and end points first!");
            return;
        }
        
        // Clear previous solution
        clearSolution();
        
        // Initialize solving metrics
        startTime = System.currentTimeMillis();
        steps = 0;
        
        // Execute appropriate algorithm
        if (useDFS) {
            statusLabel.setText("Solving with DFS (Depth-First Search)...");
            solveDFS();
        } else {
            statusLabel.setText("Solving with BFS (Breadth-First Search)...");
            solveBFS();
        }
    }
    
    /**
     * Solves the maze using Depth-First Search (DFS) with a stack
     */
    private void solveDFS() {
        Stack<Point> stack = new Stack<>();           // Stack for DFS traversal
        Map<Point, Point> parentMap = new HashMap<>(); // Tracks path relationships
        Set<Point> visited = new HashSet<>();          // Tracks visited cells
        List<Point> explorationPath = new ArrayList<>(); // Records exploration order
        
        // Start from the start point
        stack.push(startPoint);
        visited.add(startPoint);
        
        while (!stack.isEmpty()) {
            Point current = stack.pop();
            explorationPath.add(current);
            
            // Check if we've reached the end
            if (current.equals(endPoint)) {
                // Reconstruct solution path and animate
                List<Point> solutionPath = reconstructPath(parentMap);
                animateSolution(explorationPath, solutionPath, "DFS");
                return;
            }
            
            // Explore all neighbors
            for (Point neighbor : graph.get(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parentMap.put(neighbor, current);
                    stack.push(neighbor);
                }
            }
        }
        
        // If we get here, no solution exists
        statusLabel.setText("No solution exists!");
        JOptionPane.showMessageDialog(this, "No path found from start to end!");
    }
    
    /**
     * Solves the maze using Breadth-First Search (BFS) with a queue
     */
    private void solveBFS() {
        Queue<Point> queue = new LinkedList<>();      // Queue for BFS traversal
        Map<Point, Point> parentMap = new HashMap<>(); // Tracks path relationships
        Set<Point> visited = new HashSet<>();          // Tracks visited cells
        List<Point> explorationPath = new ArrayList<>(); // Records exploration order
        
        // Start from the start point
        queue.add(startPoint);
        visited.add(startPoint);
        
        while (!queue.isEmpty()) {
            Point current = queue.poll();
            explorationPath.add(current);
            
            // Check if we've reached the end
            if (current.equals(endPoint)) {
                // Reconstruct solution path and animate
                List<Point> solutionPath = reconstructPath(parentMap);
                animateSolution(explorationPath, solutionPath, "BFS");
                return;
            }
            
            // Explore all neighbors
            for (Point neighbor : graph.get(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parentMap.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }
        
        // If we get here, no solution exists
        statusLabel.setText("No solution exists!");
        JOptionPane.showMessageDialog(this, "No path found from start to end!");
    }
    
    /**
     * Reconstructs the solution path from parent relationships
     * 
     * @param parentMap Mapping of child to parent relationships
     * @return The solution path from start to end
     */
    private List<Point> reconstructPath(Map<Point, Point> parentMap) {
        List<Point> path = new ArrayList<>();
        Point current = endPoint;
        
        // Backtrack from end to start
        while (current != null && !current.equals(startPoint)) {
            path.add(current);
            current = parentMap.get(current);
        }
        
        // Add start point and reverse the path
        path.add(startPoint);
        Collections.reverse(path);
        return path;
    }
    
    /**
     * Animates the solution process (exploration and solution path)
     * 
     * @param explorationPath The sequence of cells explored
     * @param solutionPath The solution path from start to end
     * @param algorithm The algorithm used ("DFS" or "BFS")
     */
    private void animateSolution(List<Point> explorationPath, List<Point> solutionPath, String algorithm) {
        final int[] index = {0};                    // Current animation index
        final boolean[] showingExploration = {true}; // Phase flag (exploration/solution)
        
        // Create animation timer
        animationTimer = new Timer(50, e -> {
            if (showingExploration[0]) {
                // Animation phase 1: Show exploration process
                if (index[0] < explorationPath.size()) {
                    Point p = explorationPath.get(index[0]);
                    
                    // Mark cell as exploring (if not start/end)
                    if (!p.equals(startPoint) && !p.equals(endPoint)) {
                        maze[p.x][p.y] = EXPLORING;
                    }
                    
                    steps++;
                    index[0]++;
                    mazePanel.repaint();
                    
                    // Update statistics
                    long elapsed = System.currentTimeMillis() - startTime;
                    statsLabel.setText(String.format("Path length: 0 | Visited cells: %d | Time: %dms", 
                            index[0], elapsed));
                } else {
                    // Switch to solution phase
                    showingExploration[0] = false;
                    index[0] = 0;
                    
                    // Mark explored cells as visited
                    for (Point p : explorationPath) {
                        if (!p.equals(startPoint) && !p.equals(endPoint)) {
                            maze[p.x][p.y] = VISITED;
                        }
                    }
                }
            } else {
                // Animation phase 2: Show solution path
                if (index[0] < solutionPath.size()) {
                    Point p = solutionPath.get(index[0]);
                    
                    // Mark cell as solution (if not start/end)
                    if (!p.equals(startPoint) && !p.equals(endPoint)) {
                        maze[p.x][p.y] = SOLUTION;
                    }
                    
                    index[0]++;
                    mazePanel.repaint();
                } else {
                    // Animation complete
                    animationTimer.stop();
                    long elapsed = System.currentTimeMillis() - startTime;
                    
                    // Update status and statistics
                    statusLabel.setText(String.format("%s completed! Path found in %d steps.", 
                            algorithm, solutionPath.size()));
                    statsLabel.setText(String.format("Path length: %d | Visited cells: %d | Time: %dms", 
                            solutionPath.size(), explorationPath.size(), elapsed));
                    
                    // Show success message
                    JOptionPane.showMessageDialog(MazeSolverApp.this,
                            algorithm + " Solution Found!\n" +
                            "Path length: " + solutionPath.size() + "\n" +
                            "Visited cells: " + explorationPath.size() + "\n" +
                            "Time taken: " + elapsed + "ms");
                }
            }
        });
        
        // Start the animation
        animationTimer.start();
    }
    
    /**
     * Clears the current solution and resets the maze
     */
    private void clearSolution() {
        // Stop any running animation
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }
        
        // Reset solution-related cell states
        for (int i = 0; i < MAZE_SIZE; i++) {
            for (int j = 0; j < MAZE_SIZE; j++) {
                if (maze[i][j] == VISITED || maze[i][j] == SOLUTION || maze[i][j] == EXPLORING) {
                    maze[i][j] = PATH;
                }
            }
        }
        
        // Restore start and end points
        if (startPoint != null) maze[startPoint.x][startPoint.y] = START;
        if (endPoint != null) maze[endPoint.x][endPoint.y] = END;
        
        // Update UI
        statusLabel.setText("Solution cleared. Ready to solve again.");
        statsLabel.setText("Path length: 0 | Visited cells: 0 | Time: 0ms");
        mazePanel.repaint();
    }
    
    /**
     * Draws the maze on the panel
     * 
     * @param g The Graphics object for drawing
     */
    private void drawMaze(Graphics g) {
        for (int i = 0; i < MAZE_SIZE; i++) {
            for (int j = 0; j < MAZE_SIZE; j++) {
                // Calculate screen coordinates
                int x = j * CELL_SIZE;
                int y = i * CELL_SIZE;
                
                // Set color based on cell type
                switch (maze[i][j]) {
                    case WALL:      g.setColor(DARK_BROWN); break;
                    case PATH:      g.setColor(LIGHT_BROWN); break;
                    case START:     g.setColor(START_COLOR); break;
                    case END:       g.setColor(END_COLOR); break;
                    case VISITED:   g.setColor(VISITED_COLOR); break;
                    case SOLUTION:  g.setColor(SOLUTION_COLOR); break;
                    case EXPLORING: g.setColor(EXPLORING_COLOR); break;
                }
                
                // Draw cell as filled rectangle
                g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                
                // Draw grid lines
                g.setColor(GRID_LINE_COLOR);
                g.drawRect(x, y, CELL_SIZE, CELL_SIZE);
                
                // Draw start/end markers
                if (maze[i][j] == START) {
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("Arial", Font.BOLD, 14));
                    g.drawString("S", x + CELL_SIZE/2 - 5, y + CELL_SIZE/2 + 5);
                } else if (maze[i][j] == END) {
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("Arial", Font.BOLD, 14));
                    g.drawString("E", x + CELL_SIZE/2 - 5, y + CELL_SIZE/2 + 5);
                }
            }
        }
    }
    
    /**
     * Mouse listener for setting start/end points
     */
    private class MazeMouseListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            // Convert mouse coordinates to maze coordinates
            int x = e.getY() / CELL_SIZE;
            int y = e.getX() / CELL_SIZE;
            
            // Ignore invalid cells or walls
            if (!isValidCell(x, y) || maze[x][y] == WALL) return;
            
            // Set start point
            if (isSettingStart) {
                // Clear previous start
                if (startPoint != null) maze[startPoint.x][startPoint.y] = PATH;
                
                // Set new start
                startPoint = new Point(x, y);
                maze[x][y] = START;
                isSettingStart = false;
                statusLabel.setText("START point set at (" + x + ", " + y + ")");
            } 
            // Set end point
            else if (isSettingEnd) {
                // Clear previous end
                if (endPoint != null) maze[endPoint.x][endPoint.y] = PATH;
                
                // Set new end
                endPoint = new Point(x, y);
                maze[x][y] = END;
                isSettingEnd = false;
                statusLabel.setText("END point set at (" + x + ", " + y + ")");
            }
            
            // Rebuild graph with new points
            buildGraph();
            mazePanel.repaint();
        }
    }
    
    /**
     * Main method to launch the application
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Use system look and feel for native appearance
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new MazeSolverApp();
        });
    }
}