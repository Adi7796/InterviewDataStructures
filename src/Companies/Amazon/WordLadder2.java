package Companies.Amazon;

import java.util.*;

public class WordLadder2 {
    public static void main(String[] args) {
        List<String> wordList = List.of("hot", "dot", "dog", "lot", "log", "cog");
        List<List<String>> shortestLadders = findLadders("hit", "cog", wordList);

        for (List<String> ladder : shortestLadders) {
            System.out.println(ladder);
        }
    }

    public static List<List<String>> findLadders(
            String beginWord, String endWord, List<String> wordList) {
        List<List<String>> shortestLadders = new ArrayList<>();

        if (beginWord == null || endWord == null || beginWord.equals(endWord)) {
            return shortestLadders;
        }

        Set<String> remainingWords = new HashSet<>();
        for (String word : wordList) {
            remainingWords.add(word);
        }

        // Each queue entry contains a full path from beginWord.
        Queue<List<String>> queue = new LinkedList<>();
        List<String> wordsToRemove = new ArrayList<>();

        List<String> startPath = new ArrayList<>();
        startPath.add(beginWord);
        queue.offer(startPath);
        wordsToRemove.add(beginWord);

        // The level is the number of words in the path being processed.
        int currentPathLength = 0;

        while (!queue.isEmpty()) {
            List<String> currentPath = queue.poll();

            // Remove these words after all paths on the previous level used them.
            if (currentPathLength < currentPath.size()) {
                currentPathLength++;

                for (String word : wordsToRemove) {
                    remainingWords.remove(word);
                }
                wordsToRemove.clear();
            }

            String currWord = currentPath.get(currentPath.size() - 1);

            if (currWord.equals(endWord)) {
                // BFS finds a shortest ladder first, so its length sets the target.
                if (shortestLadders.isEmpty()) {
                    shortestLadders.add(new ArrayList<>(currentPath));
                } else if (currentPath.size() == shortestLadders.get(0).size()) {
                    shortestLadders.add(new ArrayList<>(currentPath));
                }
            }

            for (int i = 0; i < currWord.length(); i++) {
                // Start with the original word for each position.
                char[] letters = currWord.toCharArray();

                for (char ch = 'a'; ch <= 'z'; ch++) {
                    letters[i] = ch;
                    String newWord = new String(letters);

                    if (remainingWords.contains(newWord)) {
                        currentPath.add(newWord);

                        // Give the extended path its own list in the queue.
                        List<String> nextPath = new ArrayList<>(currentPath);
                        queue.offer(nextPath);

                        // Keep this word available to other paths on the same level.
                        wordsToRemove.add(newWord);

                        // Undo the addition before trying another word.
                        currentPath.remove(currentPath.size() - 1);
                    }
                }
            }
        }

        return shortestLadders;
    }
}

/*
let N be the number of dictionary words, L the length of a word, P the total number of paths queued,
Q the peak queue size, and D the maximum number of words in a queued path.
Time is O(NL + P × (26L² + D)). Building the set costs O(NL) if the strings need hashing.
For each path, you try 26 letters at L positions, and building and hashing each candidate string costs O(L).
Copying a path for the queue costs up to O(D) per new path.
Extra space is O(N + QD) word references, excluding the returned ladders. The dictionary stores up to N words,
and the queue can hold Q full paths of up to D words each. If you count the character storage of the generated
Java strings, the queue’s space can be up to O(QDL).

 */