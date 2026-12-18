/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * An implementation of Graph.
 * 
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph implements Graph<String> {
    
    private final List<Vertex> vertices = new ArrayList<>();
    
    // Abstraction function:
    //   Represents the weighted directed graph whose vertex labels are the
    //   labels of the Vertex objects in 'vertices'; there is an edge
    //   a -> b with weight w exactly when the Vertex labeled a has b as a
    //   target with weight w.
    // Representation invariant:
    //   - vertices is non-null and contains no null
    //   - no two Vertex objects have the same label
    //   - every target of every Vertex is the label of a Vertex in vertices
    // Safety from rep exposure:
    //   - the field is private and final
    //   - Vertex objects are never returned to clients
    //   - vertices() returns an unmodifiable copy of the labels
    //   - sources() and targets() return fresh HashMaps of immutable
    //     Strings and Integers
    
    /** Create an empty graph. */
    public ConcreteVerticesGraph() {
        checkRep();
    }
    
    /** Assert the representation invariant. */
    private void checkRep() {
        assert vertices != null;
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null;
            boolean fresh = labels.add(v.getLabel());
            assert fresh : "duplicate vertex " + v.getLabel();
        }
        for (Vertex v : vertices) {
            for (String t : v.targets().keySet()) {
                assert labels.contains(t) : "dangling edge target " + t;
            }
        }
    }
    
    /** @return the Vertex with this label, or null if there is none */
    private Vertex find(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }
    
    @Override public boolean add(String vertex) {
        if (find(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }
    
    @Override public int set(String source, String target, int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative");
        }
        int previous;
        if (weight == 0) {
            Vertex s = find(source);
            previous = (s == null) ? 0 : s.setTarget(target, 0);
        } else {
            add(source);
            add(target);
            previous = find(source).setTarget(target, weight);
        }
        checkRep();
        return previous;
    }
    
    @Override public boolean remove(String vertex) {
        Vertex doomed = find(vertex);
        if (doomed == null) {
            return false;
        }
        vertices.remove(doomed);
        for (Vertex v : vertices) {
            v.setTarget(vertex, 0); // drops incoming edges
        }
        checkRep();
        return true;
    }
    
    @Override public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            labels.add(v.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }
    
    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex v : vertices) {
            int w = v.weightTo(target);
            if (w > 0) {
                result.put(v.getLabel(), w);
            }
        }
        return result;
    }
    
    @Override public Map<String, Integer> targets(String source) {
        Vertex s = find(source);
        return (s == null) ? new HashMap<String, Integer>()
                           : new HashMap<>(s.targets());
    }
    
    /**
     * @return a readable description, e.g.
     *         "Graph[A -> {B=5}, B -> {}]" - one entry per vertex in
     *         insertion order, each listing its outgoing edges.
     */
    @Override public String toString() {
        return "Graph" + vertices;
    }
    
}

/**
 * A mutable vertex: a label together with its outgoing weighted edges.
 * This class is internal to the rep of ConcreteVerticesGraph.
 * 
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Vertex {
    
    private final String label;
    private final Map<String, Integer> targets = new TreeMap<>();
    
    // Abstraction function:
    //   Represents the vertex 'label' together with a directed edge from it
    //   to each key of 'targets', with the mapped value as the edge weight.
    // Representation invariant:
    //   label is non-null; targets has no null keys; every weight is > 0
    // Safety from rep exposure:
    //   label is private, final and immutable; targets is private, final and
    //   only ever returned as a copy.
    
    /**
     * Make a vertex with no outgoing edges.
     * 
     * @param label non-null label
     * @throws IllegalArgumentException if label is null
     */
    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("label must be non-null");
        }
        this.label = label;
        checkRep();
    }
    
    private void checkRep() {
        assert label != null;
        for (Map.Entry<String, Integer> e : targets.entrySet()) {
            assert e.getKey() != null;
            assert e.getValue() != null && e.getValue() > 0;
        }
    }
    
    /** @return this vertex's label */
    public String getLabel() {
        return label;
    }
    
    /**
     * Add, change or remove an outgoing edge.
     * 
     * @param target label of the edge's target, non-null
     * @param weight nonnegative; 0 removes the edge if present
     * @return the previous weight of the edge to target, or 0 if none
     * @throws IllegalArgumentException if target is null or weight negative
     */
    public int setTarget(String target, int weight) {
        if (target == null || weight < 0) {
            throw new IllegalArgumentException("bad target or weight");
        }
        Integer previous = (weight == 0) ? targets.remove(target)
                                         : targets.put(target, weight);
        checkRep();
        return (previous == null) ? 0 : previous;
    }
    
    /** @return weight of the edge from this vertex to target, or 0 if none */
    public int weightTo(String target) {
        Integer w = targets.get(target);
        return (w == null) ? 0 : w;
    }
    
    /** @return a copy of the outgoing edges: target label -> weight */
    public Map<String, Integer> targets() {
        return new TreeMap<>(targets);
    }
    
    /** @return e.g. "A -> {B=5, C=2}" (targets sorted by label) */
    @Override public String toString() {
        return label + " -> " + targets;
    }
    
}
