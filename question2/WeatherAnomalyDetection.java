package question2;

import java.util.Arrays;

public class WeatherAnomalyDetection {

    // The main worker method that counts valid temperature anomaly periods
    public static int countValidPeriods(int[] temperatureChanges, int lowThreshold, int highThreshold) {
        // First, handle the boring cases where we don't have any data
        if (temperatureChanges == null || temperatureChanges.length == 0) {
            return 0; // Can't have any periods if there's no data!
        }

        int n = temperatureChanges.length;
        
        // Let's prepare our prefix sum array - this will help us calculate subarray sums quickly
        int[] prefixSum = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            // Each position stores the sum up to, but not including, the current index
            prefixSum[i] = prefixSum[i - 1] + temperatureChanges[i - 1];
        }

        int count = 0; // This will keep track of how many valid periods we find

        // Now, let's look at all possible periods (subarrays) in the data
        for (int start = 0; start < n; start++) {
            for (int end = start; end < n; end++) {
                // The magic of prefix sums - get the sum between start and end in constant time
                int subarraySum = prefixSum[end + 1] - prefixSum[start];
                
                // Check if this period's temperature change is within our interesting range
                if (subarraySum >= lowThreshold && subarraySum <= highThreshold) {
                    count++; // Found a good one!
                }
            }
        }

        return count; // Tell the caller how many valid periods we found
    }

    // Helper method to run our test cases and show the results
    private static void runTest(String testName, int[] temps, int low, int high, int expected) {
        System.out.println("\nRunning test: " + testName);
        System.out.println("Temperatures: " + Arrays.toString(temps));
        System.out.println("Looking for periods between " + low + " and " + high);
        
        int result = countValidPeriods(temps, low, high);
        boolean passed = (result == expected);
        
        System.out.println("We expected " + expected + " and got " + result);
        System.out.println(passed ? "✅ Test passed!" : "❌ Test failed!");
    }

    public static void main(String[] args) {
        // Let's test with the examples from the problem statement
        runTest("Example 1 from problem", 
               new int[]{3, -1, -4, 6, 2}, 
               2, 5, 3);
        
        runTest("Example 2 from problem", 
               new int[]{-2, 3, 1, -5, 4}, 
               -1, 2, 5);
        
        // Some additional tests to make sure we've got all cases covered
        runTest("Single day that fits", 
               new int[]{3}, 
               2, 5, 1);
        
        runTest("Single day that doesn't fit", 
               new int[]{1}, 
               2, 5, 0);
        
        runTest("Empty weather data", 
               new int[]{}, 
               0, 10, 0);
        
        runTest("Mixed positive and negative changes", 
               new int[]{1, -1, 2, -2, 3}, 
               0, 2, 7);
    }
}

/*
 * How This Solution Works:
 * 
 * 1. Setting Up for Success:
 *    - We first create a prefix sum array. This is like a running total that helps us
 *      quickly calculate the sum of any period (subarray) later.
 * 
 * 2. Checking All Possible Periods:
 *    - We look at every possible start and end day combination
 *    - For each period, we use our prefix sum array to quickly get the total temp change
 * 
 * 3. Counting the Good Ones:
 *    - If a period's total change is between our low and high thresholds, we count it
 *    - Simple as that!
 * 
 * Why This Approach Works Well:
 * - The prefix sum trick lets us calculate period sums super fast
 * - We're thorough - we check every possible period exactly once
 * - It's efficient enough for realistic weather data sizes
 * 
 * Extra Thoughts:
 * - For really huge datasets (like 10+ years of daily data), we might want something faster
 * - But for normal use, this solution is clear, correct, and efficient enough
 */