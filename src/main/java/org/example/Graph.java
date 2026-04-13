package org.example;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author eduardoescobar
 */
public class Graph {
    private final List<Integer> vertices;
    private final Map<Integer, List<Edge>> adjacencyLists;

    public Graph() {
        this.vertices = new ArrayList<>();
        this.adjacencyLists = new HashMap<>();
    }

    public void addVertex(int v) {
        vertices.add(v);
        adjacencyLists.put(v, new ArrayList<>());
    }

    public void addEdge(int v1, int v2, int weight) {
        if (!adjacencyLists.containsKey(v1) || !adjacencyLists.containsKey(v2)) {
            throw new IllegalArgumentException("Both vertices must be added before an edge can be created.");
        }

        Edge edge = new Edge(v1, v2, weight);
        adjacencyLists.get(v1).add(edge);
        adjacencyLists.get(v2).add(edge);
    }

    public int getNumVertices() {
        return vertices.size();
    }

    public List<Edge> getEdges() {
        LinkedHashSet<Edge> uniqueEdges = new LinkedHashSet<>();
        // preserves insertion order

        for (int vertex : vertices) {
            uniqueEdges.addAll(adjacencyLists.get(vertex));
        }

        return new ArrayList<>(uniqueEdges);
    }

    public List<Integer> getVertices() {
        return new ArrayList<>(vertices);
    }
}
