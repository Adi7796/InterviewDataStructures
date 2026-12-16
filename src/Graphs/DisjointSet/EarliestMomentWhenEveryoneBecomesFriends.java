package Graphs.DisjointSet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EarliestMomentWhenEveryoneBecomesFriends {

    static class Log implements Comparable<Log>{
        int timestamp;
        int person_1;
        int person_2;

        public Log(int timestamp, int person_1, int person_2){
            this.timestamp = timestamp;
            this.person_1 = person_1;
            this.person_2 = person_2;
        }

        // Sort logs in ascending order of timestamp
        public int compareTo(Log log){
            return timestamp - log.timestamp;
        }
    }

    static int[] parent;
    static int[] rank;


    public static void main(String[] args) {
        int[][] logs = {{3, 0, 1}, {7, 0, 2}, {4, 3, 4}, {6, 3, 5}, {9, 2, 5}};
        int n = 6;

        parent = new int[n];
        rank = new int[n];
        for(int i = 0; i < n; i++)
        {
            parent[i] = i;
            rank[i] = 0;
        }
        System.out.println(findMinTime(logs, n));
    }

    public static int findMinTime(int[][] logs, int n)
    {
        // Convert the input array into Log objects
        List<Log> logsList = new ArrayList<Log>();
        for(int i = 0; i < logs.length; i++){
            logsList.add(new Log(logs[i][0], logs[i][1], logs[i][2]));
        }

        Collections.sort(logsList);
        // Initially, all n people are in separate components
        int numComponents = n;
        for(int j = 0; j < logsList.size(); j++)
        {
            int person_1 = logsList.get(j).person_1;
            int person_2 = logsList.get(j).person_2;

            // If both people belong to different components,
            // their friendship connects two previously disconnected groups
            if(findParent(person_1) != findParent(person_2))
            {
                // Merge the two components using Union by Rank
                unionByRank(person_1, person_2);
                // Two separate components have now become one
                numComponents--;
            }

            // If only one component remains, everyone is connected
            // Return the timestamp of the current friendship event
            if(numComponents == 1) {
                return logsList.get(j).timestamp;
            }
        }
        return -1;
    }

    public static void unionByRank(int u, int v)
    {
        int root_u = findParent(u);
        int root_v = findParent(v);
        if(u == v) return;
        if(root_u == root_v) return;

        if(rank[root_v] > rank[root_u])
        {
            parent[root_u] = root_v;
        }
        else if(rank[root_u] > rank[root_v])
        {
            parent[root_v] = root_u;
        }
        else
        {
            parent[root_v] = root_u;
            rank[root_u]++;
        }
    }

    public static int findParent(int u)
    {
        if(parent[u] == u)
        {
            return u;
        }
        return parent[u] = findParent(parent[u]);
    }
}

/*
TIME COMPLEXITY:

Initializing parent and rank arrays    - O(N)
Creating Log objects                   - O(M)
Sorting logs                           - O(M log M)
Processing all logs                    - O(M * α(N))
findParent()                           - O(α(N)) amortized
unionByRank()                          - O(α(N)) amortized

Overall Time Complexity:
O(N + M log M + M * α(N))

Simplified:
O(N + M log M)

SPACE COMPLEXITY:

Parent array                            - O(N)
Rank array                              - O(N)
Logs ArrayList                          - O(M)
Sorting auxiliary space                 - O(M) worst case

Overall Space Complexity:
O(N + M)


WHERE:
N = Number of people
M = Number of friendship logs
α(N) = Inverse Ackermann function (almost constant)
 */
