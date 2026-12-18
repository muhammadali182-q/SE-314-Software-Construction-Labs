/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * An implementation of Graph.
 * 
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteEdgesGraph implements Graph<String> {
    
    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();
    
    // Abstraction function:
    //   Represents the weighted directed graph whose vertex labels are the
    //   strings in 'vertices' and which has one edge source -> target with
    //   weight w for every Edge(source, target, w) in 'edges'.
    // Representation invariant:
    //   - vertices and edges are non-null, and vertices contains no null
    //   - every edge has a positive weight (weight 0 means "no edge")
    //   - the source and target of every edge are in vertices
    //   - no two edges in 'edges' have the same (source, target) pair
    // Safety from rep exposure:
    //   - both fields are private and final
    //   - vertices() returns an unmodifiable copy of the vertex set
    //   - sources() and targets() return fresh HashMaps of immutable
    //     Strings and Integers, never the rep itself
    //   - Edge is immutable and is never handed out to clients
    //   - add/set/remove only take immutable Strings and ints
    
    /** Create an empty graph. */
    public ConcreteEdgesGraph() {
        checkRep();
    }
    
    /** Assert the representation invariant. */
    private void checkRep() {
        assert vertices != null;
        assert edges != null;
        Set<String> seenPairs = new HashSet<>();
        for (String v : vertices) {
            assert v != null;
        }
        for (Edge e : edges) {
            assert e != null;
            assert e.getWeight() > 0;
            assert vertices.contains(e.getSource());
            assert vertices.contains(e.getTarget());
            // "\0" cannot appear in a pair key ambiguously for our purposes
            boolean fresh = seenPairs.add(e.getSource() + "\0" + e.getTarget());
            assert fresh : "duplicate edge " + e;
        }
    }
    
    /** @return index in edges of the edge source->target, or -1 if none */
    private int indexOfEdge(String source, String target) {
        for (int i = 0; i < edges.size(); i++) {
            Edge e = edges.get(i);
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                return i;
            }
        }
        return -1;
    }
    
    @Override public boolean add(String vertex) {
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }
    
    @Override public int set(String source, String target, int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative");
        }
        int index = indexOfEdge(source, target);
        int previous = (index >= 0) ? edges.get(index).getWeight() : 0;
        
        if (weight == 0) {
            if (index >= 0) {
                edges.remove(index);
            }
        } else {
            vertices.add(source);
            vertices.add(target);
            Edge updated = new Edge(source, target, weight);
            if (index >= 0) {
                edges.set(index, updated);
            } else {
                edges.add(updated);
            }
        }
        checkRep();
        return previous;
    }
    
    @Override public boolean remove(String vertex) {
        if (!vertices.remove(vertex)) {
            return false;
        }
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(vertex) || e.getTarget().equals(vertex)) {
                it.remove();
            }
        }
        checkRep();
        return true;
    }
    
    @Override public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }
    
    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }
    
    @Override public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }
    
    /**
     * @return a readable description, e.g.
     *         "Graph{vertices=[A, B, C], edges=[A -> B (5), B -> C (2)]}".
     *         Vertices are sorted; edges are listed in insertion order.
     */
    @Override public String toString() {
        return "Graph{vertices=" + new TreeSet<>(vertices)
                + ", edges=" + edges + "}";
    }
    
}

/**
 * An immutable weighted directed edge between two vertices labeled by Strings.
 * This class is internal to the rep of ConcreteEdgesGraph.
 * 
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Edge {
    
    private final String source;
    private final String target;
    private final int weight;
    
    // Abstraction function:
    //   Represents a directed edge from vertex 'source' to vertex 'target'
    //   with the given weight.
    // Representation invariant:
    //   source and target are non-null; weight >= 0
    // Safety from rep exposure:
    //   all fields are private and final, and String and int are immutable,
    //   so the getters can return them directly.
    
    /**
     * Make an edge.
     * 
     * @param source label of the source vertex, non-null
     * @param target label of the target vertex, non-null
     * @param weight nonnegative weight
     * @throws IllegalArgumentException if source or target is null or weight
     *         is negative
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must be non-null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }
    
    private void checkRep() {
        assert source != null;
        assert target != null;
        assert weight >= 0;
    }
    
    /** @return the source vertex label */
    public String getSource() {
        return source;
    }
    
    /** @return the target vertex label */
    public String getTarget() {
        return target;
    }
    
    /** @return the weight of this edge */
    public int getWeight() {
        return weight;
    }
    
    /** @return "source -> target (weight)" */
    @Override public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
    
}
