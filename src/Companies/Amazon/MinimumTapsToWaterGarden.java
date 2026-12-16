package Companies.Amazon;/*
There is a one-dimensional garden on the x-axis. The garden starts at the point
0 and ends at the point n. (i.e., the length of the garden is n).

There are n + 1 taps located at points [0, 1, ..., n] in the garden.

Given an integer n and an integer array ranges of length n + 1 where ranges[i] (0-indexed)
means the i-th tap can water the area [i - ranges[i], i + ranges[i]] if it was open.

Return the minimum number of taps that should be open to water the whole garden, If the garden cannot
be watered return -1.

Input: n = 5, ranges = [3,4,1,1,0,0]
Output: 1
Explanation: The tap at point 0 can cover the interval [-3,3]
The tap at point 1 can cover the interval [-3,5]
The tap at point 2 can cover the interval [1,3]
The tap at point 3 can cover the interval [2,4]
The tap at point 4 can cover the interval [4,4]
The tap at point 5 can cover the interval [5,5]
Opening Only the second tap will water the whole garden [0,5]
 */

public class MinimumTapsToWaterGarden {

    public static void main(String[] args) {
        int n = 5;
        int[] ranges = {3,4,1,1,0,0};

        System.out.println(minTaps(n, ranges));
    }
    public static int minTaps(int n, int[] ranges) {
        // maxReach[left] is the farthest right endpoint among
        // all tap intervals that start at left.
        int[] maxReach = new int[n + 1];

        // Here i is the tap's position.
        for (int i = 0; i <= n; i++) {
            // Clip this tap's coverage to the garden [0, n].
            int left = Math.max(i - ranges[i], 0);
            int right = Math.min(i + ranges[i], n);

            // If several intervals start here, keep the one that reaches farthest.
            maxReach[left] = Math.max(maxReach[left], right);
        }

        int taps = 0;
        int currentEnd = 0; // The chosen taps cover [0, currentEnd].
        int farthest = 0;   // Best endpoint we could reach with one more tap.

        // Here i scans possible left endpoints of tap intervals.
        for (int i = 0; i <= n; i++) {
            // Include intervals starting at i before checking the boundary.
            // A tap starting exactly at currentEnd can extend the coverage.
            farthest = Math.max(farthest, maxReach[i]);

            if (i == currentEnd) {
                // We've considered every tap that can connect to our coverage.
                if (farthest <= currentEnd) {
                    return -1; // No tap can extend the coverage past this point.
                }

                // Choose the tap that extends coverage the farthest.
                taps++;
                currentEnd = farthest;

                if (currentEnd >= n) {
                    return taps; // The whole garden is watered.
                }
            }
        }

        return -1;
    }
}
