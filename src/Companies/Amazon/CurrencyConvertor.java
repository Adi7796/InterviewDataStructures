package Companies.Amazon;

import java.util.*;

/*
Given a list of currency exchange rates, where each entry represents an exchange rate
 between two currencies, implement a currency converter that can answer queries of the form:
- Source currency
- Destination currency
- Amount to convert
Find the exchange rate between the source and destination currencies and calculate the converted amount.
 */
public class CurrencyConvertor {

    // Represents a neighbouring currency and the exchange rate
    // required to convert from the current currency to that neighbour
    static class Pair{
        int vertex;
        double wt;

        Pair(int vertex, double wt) {
            this.vertex = vertex;
            this.wt = wt;
        }
    }
    public static void main(String[] args) {
        String[][] exchangeRates = {
                {"USD", "JPY", "100"},
                {"JPY", "CHN", "20"},
                {"CHN", "THAI", "200"}
        };

        String[][] queries = {
                {"USD", "CHN", "3"},
                {"JPY", "THAI", "2"},
                {"USD", "AUD", "5"}
        };

        // Maps currency names to integer vertex IDs
        // Example: USD -> 0, JPY -> 1, CHN -> 2
        Map<String, Integer> currencyMap = new HashMap<>();
        // Adjacency list representation of the currency graph
        List<List<Pair>> adjacencyList = new ArrayList<>();

        buildGraph(currencyMap, exchangeRates, adjacencyList);
        int vertex = adjacencyList.size();

        // Process each currency conversion query independently
        for (String[] query : queries) {
            // Get the integer IDs corresponding to source and destination
            Integer from = currencyMap.get(query[0]);
            Integer to = currencyMap.get(query[1]);

            // If either currency does not exist in the graph,
            // conversion is not possible
            if (from == null || to == null) {
                System.out.println(-1.0);
                continue;
            }

            // Each query needs its own visited array
            // so that previous BFS traversals don't affect it
            boolean[] visited = new boolean[vertex];

            // Find the exchange rate between source and destination
            double exchangeRate = findExchangeRate(
                    exchangeRates, from, to, adjacencyList, vertex, visited);

            // If no path exists between the two currencies
            if (exchangeRate == -1.0) {
                System.out.println(-1.0);
                continue;
            }

            double amount = Double.parseDouble(query[2]);
            double convertedAmount = amount * exchangeRate;
            System.out.println("Exchange rate: " + exchangeRate
                    + " ::: converted amount: " + convertedAmount);
        }
    }

    public static double findExchangeRate(String[][] exchangeRates, int fromCurrency, int toCurrency,
                                       List<List<Pair>> adjacencyList, int V, boolean[] visited) {

        // BFS is used to find a path from source currency to destination
       Queue<Pair> queue = new LinkedList<>();

        // Initially, the exchange rate from a currency to itself is 1
        // This represents 100% of the original amount
       double exchangeRate = 1;

        // Start BFS from the source currency
        // Pair contains {current currency, cumulative exchange rate}
       queue.add(new Pair(fromCurrency, exchangeRate));
       visited[fromCurrency] = true;
       while(!queue.isEmpty()){
           Pair pair = queue.poll();
           int node = pair.vertex;
           // If destination is reached, return the cumulative exchange rate
           if(node == toCurrency){
               return pair.wt;
           }

           // Explore all neighbouring currencies
           for(Pair neighbour : adjacencyList.get(node)){
               if(!visited[neighbour.vertex]){
                   // Mark the currency visited to avoid revisiting it
                   visited[neighbour.vertex] = true;
                   // Multiply the current cumulative exchange rate
                   // by the rate from current currency to its neighbour
                   //
                   // Example:
                   // USD -> JPY = 100
                   // JPY -> CHN = 20
                   // Total USD -> CHN = 100 * 20 = 2000
                   exchangeRate = pair.wt * neighbour.wt;
                   // Add the neighbour to the queue along with
                   // the cumulative exchange rate from source to neighbour
                   queue.add(new Pair(neighbour.vertex, exchangeRate));
               }
           }
       }
        // Destination is unreachable from the source currency
       return -1;
    }

    public static void buildGraph(Map<String, Integer> currencyMap, String[][] exchangeRates,
                                   List<List<Pair>> adjacencyList)
    {
        int vertex = 0;
        // Iterate through all the given exchange rate relationships
        for(int i = 0; i < exchangeRates.length; i++){
            String fromCurrency = exchangeRates[i][0];
            String toCurrency = exchangeRates[i][1];
            // Assign a unique integer ID to the source currency
            // and create its adjacency list if it doesn't exist
            if(!currencyMap.containsKey(fromCurrency)){
                currencyMap.put(fromCurrency, vertex);
                adjacencyList.add(new ArrayList<>());
                vertex++;
            }
            // Assign a unique integer ID to the destination currency
            // and create its adjacency list if it doesn't exist
            if(!currencyMap.containsKey(toCurrency)){
                currencyMap.put(toCurrency, vertex);
                adjacencyList.add(new ArrayList<>());
                vertex++;
            }
            // Retrieve the integer IDs of both currencies
            int fromCurrencyNode = currencyMap.get(fromCurrency);
            int toCurrencyNode = currencyMap.get(toCurrency);
            // Parse the exchange rate into a double
            double wt = Double.parseDouble(exchangeRates[i][2]);
            addEdge(fromCurrencyNode, toCurrencyNode, wt, adjacencyList);
        }
    }

    public static void addEdge(int u, int v, double wt, List<List<Pair>> adjacencyList)
    {
        // Add the forward conversion rate
        // Example: 1 USD = 100 JPY
        adjacencyList.get(u).add(new Pair(v, wt));

        // Add the reverse conversion rate
        // Example: 1 JPY = 1/100 USD
        adjacencyList.get(v).add(new Pair(u, (double)1/wt));
    }
}

/*
TIME COMPLEXITY:

buildGraph()                     - O(V + E)
addEdge()                        - O(1) per edge
Collections / HashMap lookups    - O(1) average
findExchangeRate() (BFS)         - O(V + E) per query
Processing all Q queries         - O(Q * (V + E))

Overall Time Complexity:
O(V + E + Q * (V + E))


SPACE COMPLEXITY:

Adjacency List                   - O(V + E)
Currency Map                     - O(V)
Visited Array                    - O(V)
BFS Queue                        - O(V)

Overall Space Complexity:
O(V + E)
 */
