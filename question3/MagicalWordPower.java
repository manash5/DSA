
package question3; 

public class MagicalWordPower {
    /**
     * Finds the maximum product of lengths of two non-overlapping magical words
     * (odd-length palindromes) in the manuscript M.
     * 
     * Approach:
     * 1. Use center expansion to compute for each position:
     *    - leftMax[i]: Maximum palindrome length ending at or before index i
     *    - rightMax[i]: Maximum palindrome length starting at or after index i
     * 2. Propagate maximums using prefix/suffix arrays
     * 3. Check all split points between i and i+1 for max product of left/right words
     * 
     * Time Complexity: O(n²) from center expansion + O(n) for prefix/suffix propagation
     * Space Complexity: O(n) for leftMax and rightMax arrays
     * 
     * @param M The manuscript string (input)
     * @return Maximum product of lengths, or 0 if no valid pair exists
     */
    public static int maxPowerCombination(String M) {
        // Edge case: Need at least 2 characters to form two words
        if (M == null || M.length() < 2) {
            return 0;
        }

        int n = M.length();
        int[] leftMax = new int[n];  // Tracks max palindrome length ending at each index
        int[] rightMax = new int[n]; // Tracks max palindrome length starting at each index

        // Step 1: Find all odd-length palindromes using center expansion
        for (int center = 0; center < n; center++) {
            // Expand for odd-length palindromes (magical words)
            expandCenter(M, center, center, leftMax, rightMax);
        }

        // Step 2: Propagate leftMax to represent max palindrome length up to each index
        for (int i = 1; i < n; i++) {
            leftMax[i] = Math.max(leftMax[i], leftMax[i - 1]);
        }

        // Step 3: Propagate rightMax to represent max palindrome length from each index onward
        for (int i = n - 2; i >= 0; i--) {
            rightMax[i] = Math.max(rightMax[i], rightMax[i + 1]);
        }

        // Step 4: Find maximum product across all possible split points
        int maxProduct = 0;
        for (int i = 0; i < n - 1; i++) {
            if (leftMax[i] > 0 && rightMax[i + 1] > 0) {
                maxProduct = Math.max(maxProduct, leftMax[i] * rightMax[i + 1]);
            }
        }

        return maxProduct;
    }

    /**
     * Helper method to expand around a center and update leftMax/rightMax arrays
     * with the lengths of odd-length palindromes found.
     * 
     * @param s Input string
     * @param l Left expansion index
     * @param r Right expansion index
     * @param leftMax Array to update with max palindrome lengths ending at indices
     * @param rightMax Array to update with max palindrome lengths starting at indices
     */
    private static void expandCenter(String s, int l, int r, int[] leftMax, int[] rightMax) {
        while (l >= 0 && r < s.length() && s.charAt(l) == s.charAt(r)) {
            int length = r - l + 1;
            // Only consider odd-length palindromes (magical words)
            if (length % 2 == 1) {
                // Update leftMax[r] if current palindrome is longer
                if (length > leftMax[r]) {
                    leftMax[r] = length;
                }
                // Update rightMax[l] if current palindrome is longer
                if (length > rightMax[l]) {
                    rightMax[l] = length;
                }
            }
            l--;
            r++;
        }
    }

    // ==================== Test Cases ====================

    public static void main(String[] args) {
        // Test Case 1: Example from problem statement
        System.out.println("Test Case 1: M = \"xyzyxabc\"");
        test("xyzyxabc", 5);

        // Test Case 2: Example with longer palindromes
        System.out.println("Test Case 2: M = \"levelwowracecar\"");
        test("levelwowracecar", 35);

        // Test Case 3: Single character (no possible pair)
        System.out.println("Test Case 3: M = \"a\"");
        test("a", 0);

        // Test Case 4: Only one palindrome (whole string)
        System.out.println("Test Case 4: M = \"aba\"");
        test("aba", 1);

        // Test Case 5: Multiple palindromes but overlapping
        System.out.println("Test Case 5: M = \"aaab\"");
        test("aaab", 3);
    }

    /**
     * Helper method to run a test case and verify the result
     * 
     * @param M Input string for test case
     * @param expected Expected output for the test case
     */
    private static void test(String M, int expected) {
        int result = maxPowerCombination(M);
        System.out.println("Result: " + result);
        System.out.println("Expected: " + expected);
        System.out.println("Pass: " + (result == expected ? "Yes" : "No"));
        System.out.println();
    }
}