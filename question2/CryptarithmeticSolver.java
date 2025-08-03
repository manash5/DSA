package question2;

import java.util.*;

public class CryptarithmeticSolver {

    // Track which digits (0-9) have been used in assignments
    private static boolean[] used = new boolean[10];

    // Mapping from letter → assigned digit
    private static Map<Character, Integer> assignment = new HashMap<>();

    // List of unique letters to assign digits to
    private static List<Character> letters = new ArrayList<>();

    // Letters that appear as first character in any word (cannot be 0)
    private static Set<Character> leadingLetters = new HashSet<>();

    // The three words in uppercase for uniformity
    private static String word1, word2, word3;

    /**
     * Checks if a cryptarithmetic equation can be solved with a valid digit mapping
     * @param w1 first addend word
     * @param w2 second addend word
     * @param w3 sum word
     * @return true if valid digit assignment exists, false otherwise
     */
    public static boolean isSolvable(String w1, String w2, String w3) {
        // Convert to uppercase for case insensitivity
        word1 = w1.toUpperCase();
        word2 = w2.toUpperCase();
        word3 = w3.toUpperCase();

        // Reset state for new problem
        Arrays.fill(used, false);
        assignment.clear();
        letters.clear();
        leadingLetters.clear();

        // Collect all unique letters
        Set<Character> uniqueChars = new HashSet<>();
        for (char c : (word1 + word2 + word3).toCharArray()) {
            uniqueChars.add(c);
        }
        letters.addAll(uniqueChars);

        // Identify leading characters (cannot be zero)
        leadingLetters.add(word1.charAt(0));
        leadingLetters.add(word2.charAt(0));
        leadingLetters.add(word3.charAt(0));

        // If more than 10 unique letters, impossible to assign unique digits
        if (letters.size() > 10) {
            return false;
        }

        // Start backtracking from first letter
        return backtrack(0);
    }

    /**
     * Verifies if a specific letter-digit mapping satisfies the equation
     * @param w1 first addend word
     * @param w2 second addend word
     * @param w3 sum word
     * @param mapping predefined letter-digit mapping
     * @return true if equation holds, false otherwise
     */
    public static boolean verifyMapping(String w1, String w2, String w3, 
                                      Map<Character, Integer> mapping) {
        w1 = w1.toUpperCase();
        w2 = w2.toUpperCase();
        w3 = w3.toUpperCase();

        // Check for leading zeros
        if (mapping.get(w1.charAt(0)) == 0 || 
            mapping.get(w2.charAt(0)) == 0 || 
            mapping.get(w3.charAt(0)) == 0) {
            return false;
        }

        // Convert words to numbers
        long num1 = toNumber(w1, mapping);
        long num2 = toNumber(w2, mapping);
        long num3 = toNumber(w3, mapping);

        // Verify equation
        return num1 + num2 == num3;
    }

    /**
     * Recursive backtracking to assign digits to letters
     * @param idx current index in letters list
     * @return true if valid assignment found
     */
    private static boolean backtrack(int idx) {
        // Base case: all letters assigned
        if (idx == letters.size()) {
            return verifyMapping(word1, word2, word3, assignment);
        }

        char letter = letters.get(idx);

        // Try all possible digits (0-9)
        for (int digit = 0; digit <= 9; digit++) {
            // Skip if digit already used
            if (used[digit]) continue;

            // Skip zero for leading letters
            if (digit == 0 && leadingLetters.contains(letter)) continue;

            // Try this assignment
            assignment.put(letter, digit);
            used[digit] = true;

            // Recurse to next letter
            if (backtrack(idx + 1)) {
                return true;
            }

            // Backtrack if unsuccessful
            used[digit] = false;
            assignment.remove(letter);
        }

        return false;
    }

    /**
     * Convert word to number using current mapping
     * @param word input word
     * @param mapping letter-digit mapping
     * @return numeric value
     */
    private static long toNumber(String word, Map<Character, Integer> mapping) {
        long num = 0;
        for (char c : word.toCharArray()) {
            num = num * 10 + mapping.get(c);
        }
        return num;
    }

    /**
     * Print current assignment in alphabetical order
     */
    private static void printAssignment() {
        List<String> pairs = new ArrayList<>();
        for (var entry : assignment.entrySet()) {
            pairs.add(entry.getKey() + "=" + entry.getValue());
        }
        Collections.sort(pairs);
        System.out.println("Assignment: " + String.join(", ", pairs));
    }

    // ======= Test Cases =======
    public static void main(String[] args) {
        // Test 1: Solvable equation (SEND + MORE = MONEY)
        System.out.println("Test 1: SEND + MORE = MONEY");
        boolean solvable1 = isSolvable("SEND", "MORE", "MONEY");
        System.out.println("Solvable: " + (solvable1 ? "Yes" : "No"));
        if (solvable1) printAssignment();
        System.out.println();

        // Test 2: Unsolvable equation (CODE + BUG = DEBUG)
        System.out.println("Test 2: CODE + BUG = DEBUG");
        boolean solvable2 = isSolvable("CODE", "BUG", "DEBUG");
        System.out.println("Solvable: " + (solvable2 ? "Yes" : "No"));
        System.out.println();

        // Test 3: Verify specific mapping (STAR + MOON = NIGHT)
        System.out.println("Test 3: Verify STAR+MOON=NIGHT mapping");
        Map<Character, Integer> mapping = new HashMap<>();
        mapping.put('S', 8); mapping.put('T', 4); mapping.put('A', 2);
        mapping.put('R', 5); mapping.put('M', 7); mapping.put('O', 1);
        mapping.put('N', 9); mapping.put('I', 6); mapping.put('G', 3);
        mapping.put('H', 0);
        
        boolean valid = verifyMapping("STAR", "MOON", "NIGHT", mapping);
        System.out.println("Mapping valid? " + valid);
        System.out.println("Details:");
        System.out.println("STAR → " + toNumber("STAR", mapping));
        System.out.println("MOON → " + toNumber("MOON", mapping));
        System.out.println("NIGHT → " + toNumber("NIGHT", mapping));
        System.out.println("Sum: " + (toNumber("STAR", mapping) + toNumber("MOON", mapping)));
        System.out.println();

        // Test 4: Verify invalid mapping (CODE + BUG = DEBUG)
        System.out.println("Test 4: Verify CODE+BUG=DEBUG mapping");
        Map<Character, Integer> mapping2 = new HashMap<>();
        mapping2.put('C', 1); mapping2.put('O', 0); mapping2.put('D', 5);
        mapping2.put('E', 7); mapping2.put('B', 3); mapping2.put('U', 9);
        mapping2.put('G', 2);
        
        boolean valid2 = verifyMapping("CODE", "BUG", "DEBUG", mapping2);
        System.out.println("Mapping valid? " + valid2);
    }
}

/*
 * How This Solution Works:
 * 
 * 1. Dual Functionality:
 *    - Can solve puzzles by finding valid digit assignments (isSolvable)
 *    - Can verify given mappings (verifyMapping)
 * 
 * 2. Solving Process:
 *    - Collects all unique letters from the three words
 *    - Uses backtracking to try digit assignments
 *    - Skips invalid assignments (leading zeros, duplicate digits)
 *    - Checks equation when all letters are assigned
 * 
 * 3. Verification Process:
 *    - Converts words to numbers using provided mapping
 *    - Checks for leading zeros
 *    - Verifies if word1 + word2 = word3
 * 
 * 4. Test Cases Demonstrate:
 *    - Solving a classic puzzle (SEND+MORE=MONEY)
 *    - Handling unsolvable equations (CODE+BUG=DEBUG)
 *    - Verifying valid and invalid mappings
 * 
 * The solution efficiently handles both puzzle solving and mapping verification
 * while maintaining clear code structure and detailed documentation.
 */