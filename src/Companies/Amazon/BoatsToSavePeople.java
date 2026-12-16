package Companies.Amazon;

import java.util.Arrays;

/*
You are given an array people where people[i] is the weight of the ith person,
and an infinite number of boats where each boat can carry a maximum weight of limit.
Each boat carries at most two people at the same time, provided the sum of the weight
of those people is at most limit.

Return the minimum number of boats to carry every given person.

Example 1:

Input: people = [1,2], limit = 3
Output: 1
Explanation: 1 boat (1, 2)
Example 2:

Input: people = [3,2,2,1], limit = 3
Output: 3
Explanation: 3 boats (1, 2), (2) and (3)
Example 3:

Input: people = [3,5,3,4], limit = 5
Output: 4
Explanation: 4 boats (3), (3), (4), (5)
 */
public class BoatsToSavePeople {
    public static void main(String[] args) {
        int[] people = {3,2,2,1};
        int limit = 3;
        System.out.println(numRescueBoats(people, limit));
    }
    public static int numRescueBoats(int[] people, int limit) {
        // Sort people by weight in ascending order
        Arrays.sort(people);

        // Two pointers: lightest and heaviest person
        int left = 0;
        int right = people.length-1;
        int boats = 0;

        // Continue until everyone has been assigned a boat
        while(left <= right)
        {
            // Try to accommodate the lightest and heaviest
            // person together in the same boat
            if(left < right && people[right] + people[left] <= limit)
            {
                // Both people fit, so assign them together
                left++;
            }
            // The heaviest person is assigned a boat
            // (either alone or with the lightest person)
            right--;
            boats++;
        }

        return boats;
    }
}

/*
TIME COMPLEXITY:

Arrays.sort()                  - O(N log N)
Two-pointer traversal          - O(N)
Each person is processed       - O(1) per iteration

Overall Time Complexity:
O(N log N)


SPACE COMPLEXITY:

Two pointers (left, right)     - O(1)
Boats counter                  - O(1)
Sorting auxiliary space        - O(log N) for Java primitive array sorting

Overall Auxiliary Space:
O(log N)
 */
