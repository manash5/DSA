package question1;

import java.util.PriorityQueue; 

/**
 * Solution for maximizing tech startup revenue before acquisition.
 * Uses a greedy algorithm with priority queues to select optimal projects.
 */
public class StartupRevenueOptimizer {

    /**
     * Represents an investment opportunity with required investment and expected revenue.
     */
    static class Project {
        final int investment;
        final int revenue;

        public Project(int investment, int revenue) {
            this.investment = investment;
            this.revenue = revenue;
        }
    }

    /**
     * Calculates the maximum possible capital after completing at most k projects.
     * 
     * @param k Maximum number of projects to complete
     * @param initialCapital Starting capital
     * @param revenues Array of revenue values for each project
     * @param investments Array of required investments for each project
     * @return Maximum achievable capital
     * @throws IllegalArgumentException if inputs are invalid
     */
    public static int maximizeCapital(int k, int initialCapital, int[] revenues, int[] investments) {
        // Input validation
        if (revenues == null || investments == null || revenues.length != investments.length) {
            throw new IllegalArgumentException("Revenue and investment arrays must be non-null and of equal length");
        }
        if (k < 0) {
            throw new IllegalArgumentException("Number of projects k cannot be negative");
        }

        int n = revenues.length;
        PriorityQueue<Project> minInvestmentHeap = new PriorityQueue<>(
            (a, b) -> a.investment - b.investment);
        PriorityQueue<Integer> maxRevenueHeap = new PriorityQueue<>(
            (a, b) -> b - a);

        // Add all projects to the min-investment heap
        for (int i = 0; i < n; i++) {
            minInvestmentHeap.add(new Project(investments[i], revenues[i]));
        }

        int currentCapital = initialCapital;

        for (int i = 0; i < k; i++) {
            // Move all affordable projects to the max-revenue heap
            while (!minInvestmentHeap.isEmpty() && 
                   minInvestmentHeap.peek().investment <= currentCapital) {
                maxRevenueHeap.add(minInvestmentHeap.poll().revenue);
            }

            // If no projects are affordable, stop early
            if (maxRevenueHeap.isEmpty()) {
                break;
            }

            // Select the most profitable project
            currentCapital += maxRevenueHeap.poll();
        }

        return currentCapital;
    }

    // ===== Test Cases =====
    public static void main(String[] args) {
        runTestCase("Example 1", 
            2, 0, 
            new int[]{2, 5, 8}, new int[]{0, 2, 3},
            7);

        runTestCase("Example 2", 
            3, 1, 
            new int[]{3, 6, 10}, new int[]{1, 3, 5},
            19);

        runTestCase("No Viable Projects", 
            5, 0, 
            new int[]{10, 20}, new int[]{5, 10},
            0);

        runTestCase("Zero Investment Rounds", 
            0, 100, 
            new int[]{50}, new int[]{20},
            100);

        runTestCase("All Projects Affordable Initially", 
            2, 10, 
            new int[]{1, 2, 3}, new int[]{5, 5, 5},
            10 + 3 + 2); // 15
    }

    /**
     * Helper method to run and validate a test case.
     */
    private static void runTestCase(String description, int k, int initialCapital, 
                                  int[] revenues, int[] investments, int expected) {
        System.out.println("\n" + description);
        System.out.printf("k: %d, Initial capital: %d%n", k, initialCapital);
        
        try {
            int result = maximizeCapital(k, initialCapital, revenues, investments);
            System.out.println("Result: " + result);
            System.out.println("Status: " + 
                (result == expected ? "PASSED" : "FAILED (Expected: " + expected + ")"));
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }
}

/**
 * Explanation:
 * 
 * The algorithm uses a greedy approach to maximize capital by always selecting the most profitable
 * project that can be afforded with current capital. It works in three phases:
 * 
 * 1. Initialization: All projects are added to a min-heap sorted by investment cost.
 * 2. Project Selection: For each investment round (up to k times):
 *    a. Move all currently affordable projects to a max-heap sorted by revenue.
 *    b. Select the project with highest revenue from the max-heap.
 *    c. Add the project's revenue to current capital.
 * 3. Termination: When either k projects are completed or no more projects are affordable.
 * 
 * Time Complexity: O(n log n) for initial sorting + O(k log n) for project selection = O(n log n)
 * Space Complexity: O(n) for storing all projects in heaps.
 * 
 * This approach ensures optimal project selection at each step while efficiently managing capital.
 */