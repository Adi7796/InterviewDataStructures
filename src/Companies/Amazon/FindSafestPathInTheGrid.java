package Companies.Amazon;

import java.util.*;

/*
You are given a 0-indexed 2D matrix grid of size n x n, where (r, c) represents:

A cell containing a thief if grid[r][c] = 1
An empty cell if grid[r][c] = 0
You are initially positioned at cell (0, 0). In one move, you can move to any adjacent cell in the grid,
including cells containing thieves.

The safeness factor of a path on the grid is defined as the minimum manhattan distance from any cell in
the path to any thief in the grid.

Return the maximum safeness factor of all paths leading to cell (n - 1, n - 1).

An adjacent cell of cell (r, c), is one of the cells (r, c + 1), (r, c - 1), (r + 1, c) and (r - 1, c) if it exists.

The Manhattan distance between two cells (a, b) and (x, y) is equal to |a - x| + |b - y|, where |val|
denotes the absolute value of val.

Example 1-
Input: grid = [[1,0,0],[0,0,0],[0,0,1]]
Output: 0
Explanation: All paths from (0, 0) to (n - 1, n - 1) go through the thieves in cells (0, 0) and (n - 1, n - 1).

Example 2-
Input: grid = [[0,0,1],[0,0,0],[0,0,0]]
Output: 2
Explanation: The path depicted in the picture above has a safeness factor of 2 since:
- The closest cell of the path to the thief at cell (0, 2) is cell (0, 0). The distance between them is | 0 - 0 | + | 0 - 2 | = 2.
It can be shown that there are no other paths with a higher safeness factor.
 */
public class FindSafestPathInTheGrid {
    // Represents a cell in the grid and its current safeness score
    static class Cell implements Comparable<Cell>
    {
        int row;
        int col;
        int score;

        public Cell(int row, int col, int score)
        {
            this.row = row;
            this.col = col;
            this.score = score;
        }

        // Max Heap: process the cell having the highest safeness score first
        public int compareTo(Cell cell)
        {
            return cell.score - this.score;
        }
    }

    static int[] dc = {1, 0, -1, 0};
    static int[] dr = {0, 1, 0, -1};

    public static void main(String[] args) {
        List<List<Integer>> grid = new ArrayList<>();

        grid.add(Arrays.asList(0, 0, 1));
        grid.add(Arrays.asList(0, 0, 0));
        grid.add(Arrays.asList(0, 0, 0));
        System.out.println(maximumSafenessFactor(grid));
    }
    public static int maximumSafenessFactor(List<List<Integer>> grid)
    {
        int m = grid.size();
        int n = grid.get(0).size();
        // If source or destination contains a thief,
        // the maximum possible safeness factor is 0
        if(grid.get(0).get(0) == 1 || grid.get(m-1).get(n-1) == 1) return 0;
        // Max Heap to process cells with the highest safeness first
        PriorityQueue<Cell> pq = new PriorityQueue<>();

        // best[i][j] stores the maximum safeness factor
        // with which we can reach cell (i, j)
        int[][] best = new int[m][n];
        for(int i=0; i<m; i++)
        {
            Arrays.fill(best[i], -1);
        }

        // Phase 1: Calculate the distance of every cell
        // from its nearest thief using Multi-Source BFS
        int[][] dist = createDistGrid(grid, m, n);
        // Source cell's safeness is its distance from the nearest thief
        best[0][0] = dist[0][0];
        // Start Modified Dijkstra from the source cell
        pq.add(new Cell(0, 0, best[0][0]));

        while(!pq.isEmpty())
        {
            // Extract the cell with the maximum safeness score
            Cell curr = pq.poll();
            int row = curr.row;
            int col = curr.col;
            int currScore = curr.score;

            // If destination is reached, return its maximum safeness
            if(row == m-1 && col == n-1) return currScore;
            // Skip outdated entries if a better safeness score
            // has already been found for this cell
            if(currScore < best[row][col]) continue;

            for(int k=0; k<4; k++)
            {
                int adjr = row + dr[k];
                int adjc = col + dc[k];

                if(adjr < 0 || adjr >= m || adjc <0 || adjc >=n || grid.get(adjr).get(adjc) == 1) continue;
                // Path safeness is the minimum of:
                // 1. Current path's safeness
                // 2. Neighbour's distance from the nearest thief
                //
                // We use MIN because the weakest/least safe cell
                // determines the safeness of the entire path
                int safeness = Math.min(currScore, dist[adjr][adjc]);
                // If this path provides a better safeness score
                // than the previously known path to this neighbour
                if(safeness > best[adjr][adjc])
                {
                    best[adjr][adjc] = safeness;
                    // Update the maximum safeness found so far
                    pq.add(new Cell(adjr, adjc, safeness));
                }
            }
        }
        // No positive-safeness path found
        return 0;
    }

    public static int[][] createDistGrid(List<List<Integer>> grid, int m, int n)
    {
        // dist[i][j] stores the minimum Manhattan distance
        // of cell (i, j) from its nearest thief
        int[][] dist = new int[m][n];
        Queue<Cell> queue = new LinkedList<>();
        for(int i=0; i<m; i++)
        {
            Arrays.fill(dist[i], -1);
        }

        // Add ALL thief cells as BFS starting points
        // Every thief has distance 0 from itself
        for(int i=0; i<m; i++)
        {
            for(int j=0; j<n; j++)
            {
                if(grid.get(i).get(j) == 1)
                {
                    dist[i][j] = 0;
                    queue.add(new Cell(i, j, 0));
                }
            }
        }

        // Perform Multi-Source BFS
        while(!queue.isEmpty())
        {
            Cell curr = queue.poll();
            int row = curr.row;
            int col = curr.col;
            int currScore = curr.score;


            for(int k=0; k<4; k++)
            {
                int adjr = row + dr[k];
                int adjc = col + dc[k];

                // Visit only valid, empty and previously unvisited cells
                if(isValid(m, n, adjr, adjc, grid, dist))
                {
                    // Distance of neighbour = current distance + 1
                    dist[adjr][adjc] = currScore + 1;
                    queue.add(new Cell(adjr, adjc, currScore + 1));
                }
            }
        }
        return dist;
    }

    public static boolean isValid(int m, int n, int row, int col, List<List<Integer>> grid, int[][] dist)
    {
        return row >=0 && row < m && col >=0 && col < n && grid.get(row).get(col) == 0 && dist[row][col] == -1;
    }
}
/*
TIME COMPLEXITY:

createDistGrid() (Multi-Source BFS)  - O(m * n)
Initializing dist[][]                - O(m * n)
Processing all thief positions       - O(m * n)
BFS traversal                        - O(m * n)

Modified Dijkstra:
Initializing best[][]                - O(m * n)
PriorityQueue insertion              - O(log(m * n))
PriorityQueue poll                   - O(log(m * n))
Exploring 4 neighbours per cell      - O(1) per cell
Processing all cells                 - O(m * n * log(m * n))

Overall Time Complexity:
O(m * n * log(m * n))

SPACE COMPLEXITY:

Distance Grid (dist[][])             - O(m * n)
Best Safeness Grid (best[][])        - O(m * n)
Multi-Source BFS Queue               - O(m * n)
PriorityQueue (Max Heap)             - O(m * n)
Direction Arrays                     - O(1)

Overall Space Complexity:
O(m * n)
 */