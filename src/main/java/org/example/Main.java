package org.example;

import java.util.List;

/**
 *
 * @author eduardoescobar
 */
public class Main {
    public static void main(String[] args) {
        Graph graph = new Graph();

        for (int vertex = 0; vertex <= 9; vertex++) {
            graph.addVertex(vertex);
        }

        graph.addEdge(0, 3, 2);
        graph.addEdge(1, 3, 1);
        graph.addEdge(2, 5, 6);
        graph.addEdge(3, 6, 1);
        graph.addEdge(4, 7, 2);
        graph.addEdge(5, 8, 1);
        graph.addEdge(6, 9, 1);
        // vertices 0,1,3,6,9 should be in the same connected component (as we can see in the graph from hw)
        // vertices 2,5,8 should also be in the same connected component (as we can see in the graph from hw)
        // vertices 4,7 should also be in the same connected component (as we can see in the graph from hw)
        // therefore should only have 3 different component #'s

        int[] components = parallelConnectedComponents(graph);

        System.out.println("Connected Components");
        System.out.println("Vertex \t Comp #");
        for (int vertex = 0; vertex < components.length; vertex++) {
            System.out.println(vertex + " \t\t\t" + components[vertex]);
        }
    }

    public static int[] parallelConnectedComponents(Graph g) {
        int unionFindSize = 0;
        for (int vertex : g.getVertices()) {
            unionFindSize = Math.max(unionFindSize, vertex + 1);
        }

        UnionFind unionFind = new UnionFind(unionFindSize);
        List<Edge> edges = g.getEdges();
        int midpoint = edges.size() / 2;

        Thread firstThread = new Thread(() -> processEdges(edges, 0, midpoint, unionFind));
        Thread secondThread = new Thread(() -> processEdges(edges, midpoint, edges.size(), unionFind));

        firstThread.start();
        secondThread.start();

        try {
            firstThread.join();
            secondThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("An error with connected components computation has occurred", e);
        }

        return unionFind.createComponentArray();
    }

    private static void processEdges(List<Edge> edges, int start, int end, UnionFind unionFind) {
        for (int i = start; i < end; i++) {
            Edge edge = edges.get(i);
            unionFind.union(edge.v1, edge.v2);
        }
    }
}
