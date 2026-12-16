package Companies.Amazon;

import java.util.*;

/*
Given a list of currency conversion pairs, where each conversion has a fixed fee, find the minimum
total conversion fee required to convert a source currency into a destination currency.
 */
public class CurrencyConvertorDijkstras {

    static class Pair implements Comparable<Pair>{
        int vertex;
        int fees;

        public Pair(int vertex, int fees) {
            this.vertex = vertex;
            this.fees = fees;
        }

        // PriorityQueue processes the currency with the minimum fee first
        @Override
        public int compareTo(Pair o) {
            return fees - o.fees;
        }
    }

    public static void main(String[] args) {
        String[][] conversions = {
                {"USD", "EUR", "2"},
                {"USD", "JPY", "12"},
                {"USD", "CAD", "9"},
                {"EUR", "GBP", "1"},
                {"EUR", "JPY", "7"},
                {"GBP", "JPY", "2"},
                {"GBP", "USD", "4"},
                {"JPY", "AUD", "3"},
                {"CAD", "AUD", "1"},
                {"AUD", "NZD", "0"},
                {"NZD", "CAD", "2"},
                {"CHF", "SEK", "4"}
        };

        String[][] queries = {
                {"USD", "JPY"}, // 5 via EUR and GBP, cheaper than the direct fee of 12
                {"USD", "AUD"}, // 8 via EUR, GBP, and JPY
                {"EUR", "AUD"}, // 6 via GBP and JPY
                {"GBP", "EUR"}, // 6 via USD
                {"USD", "CAD"}, // 9 via the direct conversion
                {"AUD", "NZD"}, // 0 via a zero-fee conversion
                {"NZD", "AUD"}, // 3 via CAD
                {"EUR", "EUR"}, // 0 for the same currency
                {"JPY", "USD"}, // -1 because the directed edges offer no route back
                {"USD", "CHF"}, // -1 because CHF is in a separate component
                {"CHF", "SEK"}, // 4 via the direct conversion
                {"SEK", "CHF"}  // -1 because the reverse conversion isn't listed
        };

        // Maps currency names to unique integer vertex IDs
        Map<String, Integer> currencyMap = new HashMap<>();
        // Adjacency list representing the directed weighted graph
        List<List<Pair>> adjacencyList = new ArrayList<>();
        buildGraph(currencyMap, conversions, adjacencyList);
        int vertex = adjacencyList.size();

        // Process each source-destination query independently
        for (String[] query : queries)
        {
            Integer from = currencyMap.get(query[0]);
            Integer to = currencyMap.get(query[1]);

            // If either currency is unknown, conversion is impossible
            if (from == null || to == null) {
                System.out.println("Min Fees : -1");
                continue;
            }

            int minFees = findMinFees(
                    conversions, from, to, adjacencyList, vertex);

            System.out.println("Min Fees : " + minFees);
        }
    }

    public static int findMinFees(String[][] conversions, int fromCurrency, int toCurrency,
                                  List<List<Pair>> adjacencyList, int V)
    {
        // Min Heap: currency with the lowest accumulated fee is processed first
        PriorityQueue<Pair> queue = new PriorityQueue<>();
        // Start from the source currency with an initial fee of 0
        queue.add(new Pair(fromCurrency, 0));
        // Stores the minimum known conversion fee to reach each currency
        int[] minFees = new int[V];
        // Initially, all currencies are considered unreachable
        Arrays.fill(minFees, Integer.MAX_VALUE);
        // Source currency requires no conversion fee
        minFees[fromCurrency] = 0;

        while(!queue.isEmpty())
        {
            Pair currPair = queue.poll();
            // Explore all outgoing conversion edges from the current currency
            for (Pair p : adjacencyList.get(currPair.vertex)) {
                // Calculate the total fee to reach the neighbouring currency
                int newFees = minFees[currPair.vertex] + p.fees;
                // If the newly calculated fee is smaller,
                // update the minimum fee and add it to the Min Heap
                if (minFees[p.vertex] > newFees) {
                    minFees[p.vertex] = newFees;
                    // Add the updated currency and its accumulated fee
                    // to the PriorityQueue for further exploration
                    queue.add(new Pair(p.vertex, minFees[p.vertex]));
                }
            }
        }

        // If destination is unreachable, return -1
        // Otherwise, return the minimum conversion fee
        return minFees[toCurrency] == Integer.MAX_VALUE ? -1 : minFees[toCurrency];
    }

    public static void buildGraph(Map<String, Integer> currencyMap, String[][] exchangeRates,
                                  List<List<Pair>> adjacencyList)
    {
        int vertex = 0;
        for(int i = 0; i < exchangeRates.length; i++){
            String fromCurrency = exchangeRates[i][0];
            String toCurrency = exchangeRates[i][1];
            // Assign a unique vertex ID to the source currency
            // Create its adjacency list if it does not already exist
            if(!currencyMap.containsKey(fromCurrency)){
                currencyMap.put(fromCurrency, vertex);
                adjacencyList.add(new ArrayList<>());
                vertex++;
            }
            // Assign a unique vertex ID to the destination currency
            // Create its adjacency list if it does not already exist
            if(!currencyMap.containsKey(toCurrency)){
                currencyMap.put(toCurrency, vertex);
                adjacencyList.add(new ArrayList<>());
                vertex++;
            }
            int fromCurrencyNode = currencyMap.get(fromCurrency);
            int toCurrencyNode = currencyMap.get(toCurrency);
            int fees = Integer.parseInt(exchangeRates[i][2]);
            // Add a directed edge from source to destination
            addEdge(fromCurrencyNode, toCurrencyNode, fees, adjacencyList);
        }
    }

    public static void addEdge(int u, int v, int fees, List<List<Pair>> adjacencyList)
    {
        adjacencyList.get(u).add(new Pair(v, fees));
    }
}

/*
TIME COMPLEXITY:

buildGraph()                       - O(V + E)
addEdge()                          - O(1) per edge
HashMap lookups                    - O(1) average
Arrays.fill(minFees)               - O(V)
PriorityQueue insertion            - O(log E)
PriorityQueue poll                 - O(log E)
Processing all edges (Dijkstra)    - O(E log E)
findMinFees() per query            - O(V + E log E)
Processing all Q queries           - O(Q * (V + E log E))

Overall Time Complexity:
O(V + E + Q * (V + E log E))

SPACE COMPLEXITY:

Adjacency List                     - O(V + E)
Currency Map                       - O(V)
minFees Array                      - O(V)
PriorityQueue                      - O(E) worst case

Overall Space Complexity:
O(V + E)
 */