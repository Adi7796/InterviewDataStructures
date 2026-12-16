package Companies.Amazon;

import java.util.LinkedList;
import java.util.Queue;

public class RottenOranges {
    static class Cell{
        int row;
        int col;

        public Cell(int row, int col)
        {
            this.row = row;
            this.col = col;
        }
    }
    public static void main(String[] args) {
        int[][] grid = {{2,1,1},{1,1,0},{0,1,1}};
        System.out.println(orangesRotting(grid));
    }

    public static int orangesRotting(int[][] grid) {
        Queue<Cell> queue = new LinkedList<>();
        int m = grid.length;
        int n = grid[0].length;

        int[] dc = {1, 0, -1, 0};
        int[] dr = {0, 1, 0, -1};
        int fresh = 0;
        for(int i=0; i<m; i++)
        {
            for(int j=0; j<n; j++)
            {
                if(grid[i][j] == 2){
                    queue.add(new Cell(i, j));
                }
                else if(grid[i][j] == 1) fresh++;
            }
        }

        int mins = 0;
        while(!queue.isEmpty())
        {
            int level = queue.size();
            while(level-- > 0)
            {
                Cell curr = queue.poll();
                int row = curr.row;
                int col = curr.col;

                for(int k=0; k<4; k++)
                {
                    int adjr = row + dr[k];
                    int adjc = col + dc[k];
                    if(isValid(adjr, adjc, m, n, grid))
                    {
                        fresh--;
                        grid[adjr][adjc] = 2;
                        queue.add(new Cell(adjr, adjc));
                    }
                }
            }
            mins++;
        }
        return fresh == 0 ? mins : -1;
    }

    public static boolean isValid(int r, int c, int m, int n, int[][] grid)
    {
        return r>=0 && r<m && c>=0 && c<n && grid[r][c] == 1;
    }
}
