package question3; 
import java.util.*;

public class PatternSubsequenceCounter {

    /**
     * Counts the maximum number of times p2 can appear as a subsequence
     * in the string formed by repeating p1 exactly t1 times.
     * Uses cycle detection for efficiency with large t1 (e.g., 1e9).
     *
     * @param p1 Base pattern to repeat
     * @param t1 Number of times to repeat p1 (can be very large)
     * @param p2 Pattern to extract as a subsequence
     * @param t2 Unused in calculation (output is maximum possible, not bounded by t2)
     * @return Maximum number of full p2 subsequences extractable from p1 repeated t1 times
     */
    public static long maxSubsequenceCount(String p1, long t1, String p2, long t2) {
        // Edge case handling: null/empty patterns or zero repetitions
        if (p1 == null || p2 == null || p1.isEmpty() || p2.isEmpty() || t1 == 0) {
            return 0;
        }

        int n = p2.length();
        // Precompute for each state (partial match of p2) the outcomes after one p1 repetition:
        // - completions[state]: Number of full p2 matches completed in one p1 repetition starting at 'state'
        // - nextStates[state]: The next state (partial match) after processing one p1 repetition
        long[] completions = new long[n];
        int[] nextStates = new int[n];

        for (int state = 0; state < n; state++) {
            int currentState = state;
            long comp = 0;
            // Process one full p1 repetition to determine completions and next state
            for (char c : p1.toCharArray()) {
                if (c == p2.charAt(currentState)) {
                    currentState++;
                    if (currentState == n) {
                        comp++;         // Completed one full p2
                        currentState = 0; // Reset to allow overlapping matches
                    }
                }
            }
            completions[state] = comp;
            nextStates[state] = currentState;
        }

        long totalCompletions = 0;
        int currentState = 0;
        // Track states to detect cycles (for large t1 optimization)
        Map<Integer, Long[]> stateMap = new HashMap<>(); // Key: state, Value: {rep_index, total_completions}

        for (long rep = 0; rep < t1; rep++) {
            if (stateMap.containsKey(currentState)) {
                // Cycle detected: Skip redundant iterations using arithmetic
                Long[] firstOccurrence = stateMap.get(currentState);
                long firstRep = firstOccurrence[0];
                long firstCompletions = firstOccurrence[1];
                long cycleLength = rep - firstRep;
                long cycleCompletions = totalCompletions - firstCompletions;
                long remainingReps = t1 - rep;
                long cycles = remainingReps / cycleLength;
                totalCompletions += cycles * cycleCompletions;
                rep += cycles * cycleLength; // Advance repetitions
                
                // Process remaining reps (if any)
                for (long i = 0; i < remainingReps % cycleLength; i++) {
                    totalCompletions += completions[currentState];
                    currentState = nextStates[currentState];
                }
                break; // All repetitions processed
            } else {
                // Record state and process normally
                stateMap.put(currentState, new Long[]{rep, totalCompletions});
                totalCompletions += completions[currentState];
                currentState = nextStates[currentState];
            }
        }
        return totalCompletions;
    }

    // ==================== Test Cases ====================

    public static void main(String[] args) {
        // Test Case 1: Given example (p1="bca", t1=6, p2="ba")
        System.out.println("Test Case 1: p1='bca', t1=6, p2='ba'");
        long result1 = maxSubsequenceCount("bca", 6, "ba", 3);
        System.out.println("Expected: 6, Got: " + result1);
        System.out.println("Pass: " + (result1 == 6 ? "Yes" : "No"));
        System.out.println();

        // Test Case 2: p2 not found in p1 (p1="abc", p2="xyz")
        System.out.println("Test Case 2: p1='abc', t1=3, p2='xyz'");
        long result2 = maxSubsequenceCount("abc", 3, "xyz", 1);
        System.out.println("Expected: 0, Got: " + result2);
        System.out.println("Pass: " + (result2 == 0 ? "Yes" : "No"));
        System.out.println();

        // Test Case 3: p1 and p2 are the same (p1="aa", p2="aa")
        System.out.println("Test Case 3: p1='aa', t1=3, p2='aa'");
        long result3 = maxSubsequenceCount("aa", 3, "aa", 2);
        System.out.println("Expected: 3, Got: " + result3);
        System.out.println("Pass: " + (result3 == 3 ? "Yes" : "No"));
        System.out.println();

        // Test Case 4: Single-character p2 (p1="abc", p2="b")
        System.out.println("Test Case 4: p1='abc', t1=2, p2='b'");
        long result4 = maxSubsequenceCount("abc", 2, "b", 2);
        System.out.println("Expected: 2, Got: " + result4);
        System.out.println("Pass: " + (result4 == 2 ? "Yes" : "No"));
    }
}