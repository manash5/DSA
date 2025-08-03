package question4; 
import java.util.*;

/**
 * SecureTransmission models a network of company offices connected by secure communication links.
 * Each link between offices has a maximum signal strength limit for message transmission.
 * 
 * This class provides functionality to check if a message can be securely transmitted
 * from one office to another without exceeding the specified maximum signal strength
 * on any link along the path.
 */
public class SecureTransmission {
    private final List<List<int[]>> graph;  // Adjacency list representation of the network
    private final int n;  // Total number of offices (nodes)

    /**
     * Initializes the network with offices and communication links.
     * 
     * @param n The number of offices (nodes) in the network
     * @param links Array of communication links where each link is represented as
     *             [officeA, officeB, strength] indicating an undirected connection
     *             between officeA and officeB with the given signal strength
     */
    public SecureTransmission(int n, int[][] links) {
        this.n = n;
        this.graph = new ArrayList<>(n);
        
        // Initialize adjacency list for each office
        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }
        
        // Add each communication link to the graph (undirected)
        for (int[] link : links) {
            int officeA = link[0];
            int officeB = link[1];
            int strength = link[2];
            
            // Add edge in both directions since the network is undirected
            graph.get(officeA).add(new int[]{officeB, strength});
            graph.get(officeB).add(new int[]{officeA, strength});
        }
    }

    /**
     * Determines if a message can be securely transmitted from sender to receiver
     * without using any communication link with strength >= maxStrength.
     * 
     * @param sender The originating office for the message
     * @param receiver The destination office for the message
     * @param maxStrength The maximum allowed signal strength (exclusive) for any
     *                   link in the transmission path
     * @return true if a valid transmission path exists, false otherwise
     */
    public boolean canTransmit(int sender, int receiver, int maxStrength) {
        // Trivial case: sender and receiver are the same office
        if (sender == receiver) {
            return true;
        }
        
        // Track visited offices to prevent cycles
        boolean[] visited = new boolean[n];
        Queue<Integer> queue = new LinkedList<>();
        
        // Start BFS from sender office
        queue.offer(sender);
        visited[sender] = true;
        
        while (!queue.isEmpty()) {
            int currentOffice = queue.poll();
            
            // Explore all connected offices
            for (int[] connection : graph.get(currentOffice)) {
                int neighbor = connection[0];
                int strength = connection[1];
                
                // Only consider this connection if:
                // 1. The neighbor hasn't been visited yet
                // 2. The link strength is strictly less than maxStrength
                if (!visited[neighbor] && strength < maxStrength) {
                    // Found the receiver office
                    if (neighbor == receiver) {
                        return true;
                    }
                    
                    // Mark as visited and add to queue for further exploration
                    visited[neighbor] = true;
                    queue.offer(neighbor);
                }
            }
        }
        
        // Exhausted all possible paths without finding receiver
        return false;
    }

    /**
     * Test cases to verify the implementation matches expected behavior.
     * Includes the original problem examples and additional edge cases.
     */
    
    public static void main(String[] args) {
        // Original example as in the question
        int[][] links = {
            {0, 2, 4},
            {2, 3, 1},
            {2, 1, 3},
            {4, 5, 5}
        };
        SecureTransmission st = new SecureTransmission(6, links);

        System.out.println("Original test cases:");
        System.out.println("canTransmit(2, 3, 2): " + st.canTransmit(2, 3, 2)); // Expected: true (edge 2-3 has strength 1 < 2)
        System.out.println("canTransmit(1, 3, 3): " + st.canTransmit(1, 3, 3)); // Expected: false (edge 1-2 is 3, not < 3)
        System.out.println("canTransmit(2, 0, 3): " + st.canTransmit(2, 0, 3)); // Expected: false (edge 0-2 is 4, no path under 3)
        System.out.println("canTransmit(0, 5, 6): " + st.canTransmit(0, 5, 6)); // Expected: false (no connection between these components)

        System.out.println("\nAdditional test cases:");

        // Test case: direct connection with low strength
        System.out.println("canTransmit(4, 5, 6): " + st.canTransmit(4, 5, 6)); // Expected: true (edge strength 5 < 6)

        // Test case: same node
        System.out.println("canTransmit(0, 0, 1): " + st.canTransmit(0, 0, 1)); // Expected: true

        // Test case: disconnected nodes
        System.out.println("canTransmit(1, 4, 10): " + st.canTransmit(1, 4, 10)); // Expected: false

        // Test case: path involving multiple edges under maxStrength
        // Add additional edges to form a path from 1 -> 3: Add edge 1 - 4 (strength 2), 4 - 3 (strength 2)
        int[][] extendedLinks = {
            {0, 2, 4},
            {2, 3, 1},
            {2, 1, 3},
            {4, 5, 5},
            {1, 4, 2},
            {4, 3, 2}
        };
        SecureTransmission st2 = new SecureTransmission(6, extendedLinks);

        System.out.println("\nExtended graph test cases:");
        System.out.println("canTransmit(1, 3, 3) with extended graph: " + st2.canTransmit(1, 3, 3)); 
        // Expected: true because path 1 -> 4 (2), 4 -> 3 (2) - both < 3

        System.out.println("canTransmit(1, 3, 2) with extended graph: " + st2.canTransmit(1, 3, 2)); 
        // Expected: false because edges have strength 2, which is not < 2

        // Edge case: maxStrength very high -> all paths allowed except non-connected
        System.out.println("canTransmit(0, 5, 10): " + st2.canTransmit(0, 5, 10)); 
        // Expected: true if connected, but 0 and 5 belong to different components with no connecting edges
        // In extendedLinks, 1 is now connected to 4 and 4 to 3, still no link to 0->5, so false
    }
}