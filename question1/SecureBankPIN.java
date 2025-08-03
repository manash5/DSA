package question1; 

import java.util.ArrayList;
import java.util.List;

/**
 * Solution for Secure Bank PIN Policy Upgrade problem.
 * Calculates minimum changes needed to make a PIN strong according to security rules.
 */
public class SecureBankPIN {

    /**
     * Checks if a PIN meets all security requirements and calculates minimum changes needed.
     * 
     * @param pin The PIN string to evaluate
     * @return Minimum number of changes required (0 if already strong)
     * @throws IllegalArgumentException if pin is null
     */
    public static int minimumChangesForStrongPIN(String pin) {
        if (pin == null) {
            throw new IllegalArgumentException("PIN cannot be null");
        }

        int n = pin.length();
        
        // Track presence of required character types
        boolean hasLower = false, hasUpper = false, hasDigit = false;
        for (char c : pin.toCharArray()) {
            if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isDigit(c)) hasDigit = true;
        }
        int missingTypes = (!hasLower ? 1 : 0) + (!hasUpper ? 1 : 0) + (!hasDigit ? 1 : 0);

        // Find all runs of 3+ repeating characters
        List<Integer> runs = new ArrayList<>();
        for (int i = 0; i < n; ) {
            int j = i;
            while (j < n && pin.charAt(j) == pin.charAt(i)) j++;
            int runLength = j - i;
            if (runLength >= 3) runs.add(runLength);
            i = j;
        }

        // Case 1: PIN too short (<6 characters)
        if (n < 6) {
            return Math.max(6 - n, missingTypes);
        }

        // Case 2: PIN length within valid range (6-20)
        if (n <= 20) {
            int replacements = 0;
            for (int run : runs) replacements += run / 3;
            return Math.max(replacements, missingTypes);
        }

        // Case 3: PIN too long (>20 characters)
        int overLength = n - 20;
        int remainingDeletions = overLength;
        int[] runArray = runs.stream().mapToInt(Integer::intValue).toArray();

        // Prioritize deletions where they reduce replacements most efficiently
        for (int mod = 0; mod < 3 && remainingDeletions > 0; mod++) {
            for (int i = 0; i < runArray.length && remainingDeletions > 0; i++) {
                if (runArray[i] < 3 || runArray[i] % 3 != mod) continue;
                
                int deletions = mod + 1; // Number of deletions to save one replacement
                if (remainingDeletions >= deletions) {
                    runArray[i] -= deletions;
                    remainingDeletions -= deletions;
                }
            }
        }

        // Calculate remaining replacements after deletions
        int replacements = 0;
        for (int run : runArray) {
            if (run >= 3) replacements += run / 3;
        }

        return overLength + Math.max(replacements, missingTypes);
    }

    // ===== Test Cases =====
    public static void main(String[] args) {
        runTest("Example 1 (Too short)", "X1!", 3);
        runTest("Example 2 (Missing types)", "123456", 2);
        runTest("Example 3 (Already strong)", "Aa1234!", 0);
        runTest("Long PIN with repeats", "AAAAAABBBBBBCCCCCCDDDDDD", 8);
        runTest("Edge case minimum length", "Aa1Aa1", 0);
        runTest("All missing types", "!!!!!!", 3);
    }

    private static void runTest(String description, String pin, int expected) {
        System.out.println("\n" + description);
        System.out.println("PIN: " + pin);
        int result = minimumChangesForStrongPIN(pin);
        System.out.printf("Result: %d | Expected: %d | %s%n",
            result, expected, result == expected ? "PASS" : "FAIL");
    }
}

/**
 * Explanation:
 * 
 * The algorithm follows a systematic approach to evaluate and fix PINs:
 * 
 * 1. Character Type Check:
 *    - Scans PIN for lowercase, uppercase, and digit presence
 *    - Counts missing types (0-3)
 * 
 * 2. Repeating Sequence Detection:
 *    - Finds all runs of 3+ identical consecutive characters
 * 
 * 3. Length-Based Handling:
 *    - Short PINs (<6): Changes = max(chars to add, missing types)
 *    - Valid length (6-20): Changes = max(replacements for repeats, missing types)
 *    - Long PINs (>20): 
 *      a. First removes excess characters optimally from repeating sequences
 *      b. Then calculates remaining replacements needed
 *      c. Returns deletions + max(replacements, missing types)
 * 
 * The solution efficiently handles all cases while minimizing changes through
 * optimal deletion strategy in long PINs.
 */