/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 * 
 * This class runs the GraphInstanceTest tests against ConcreteVerticesGraph, as
 * well as tests for that particular implementation.
 * 
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {
    
    /*
     * Provide a ConcreteVerticesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }
    
    /*
     * Testing ConcreteVerticesGraph...
     */
    
    // Testing strategy for ConcreteVerticesGraph.toString()
    //   graph: empty / vertices without edges / vertices with edges
    //   vertices print in insertion order, targets sorted by label
    
    @Test
    public void testToStringEmpty() {
        assertEquals("Graph[]", new ConcreteVerticesGraph().toString());
    }
    
    @Test
    public void testToStringVerticesOnly() {
        ConcreteVerticesGraph g = new ConcreteVerticesGraph();
        g.add("A");
        g.add("B");
        assertEquals("Graph[A -> {}, B -> {}]", g.toString());
    }
    
    @Test
    public void testToStringWithEdges() {
        ConcreteVerticesGraph g = new ConcreteVerticesGraph();
        g.set("A", "C", 2);
        g.set("A", "B", 5);
        assertEquals("Graph[A -> {B=5, C=2}, C -> {}, B -> {}]", g.toString());
    }
    
    @Test
    public void testToStringAfterRemove() {
        ConcreteVerticesGraph g = new ConcreteVerticesGraph();
        g.set("A", "B", 5);
        g.remove("B");
        assertEquals("Graph[A -> {}]", g.toString());
    }
    
    /*
     * Testing Vertex...
     */
    
    // Testing strategy for Vertex
    //   constructor: valid label / null label
    //   setTarget: new edge / update / weight 0 removes / weight 0 with no
    //              edge / negative weight / null target
    //   weightTo: existing edge / missing edge
    //   targets(): empty / several; result is a copy
    //   toString: no targets / several targets
    
    @Test
    public void testVertexNewHasLabelAndNoTargets() {
        Vertex v = new Vertex("A");
        assertEquals("A", v.getLabel());
        assertEquals(Collections.emptyMap(), v.targets());
        assertEquals(0, v.weightTo("B"));
    }
    
    @Test
    public void testVertexSetTargetNewAndUpdate() {
        Vertex v = new Vertex("A");
        assertEquals(0, v.setTarget("B", 3));
        assertEquals(3, v.weightTo("B"));
        assertEquals(3, v.setTarget("B", 8));
        assertEquals(8, v.weightTo("B"));
    }
    
    @Test
    public void testVertexSetTargetZeroRemoves() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 3);
        assertEquals(3, v.setTarget("B", 0));
        assertEquals(0, v.weightTo("B"));
        assertTrue(v.targets().isEmpty());
    }
    
    @Test
    public void testVertexSetTargetZeroWithNoEdge() {
        Vertex v = new Vertex("A");
        assertEquals(0, v.setTarget("B", 0));
        assertTrue(v.targets().isEmpty());
    }
    
    @Test
    public void testVertexTargetsIsACopy() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 1);
        Map<String, Integer> copy = v.targets();
        copy.put("C", 9);
        copy.remove("B");
        Map<String, Integer> expected = new HashMap<>();
        expected.put("B", 1);
        assertEquals(expected, v.targets());
    }
    
    @Test
    public void testVertexToString() {
        Vertex v = new Vertex("A");
        assertEquals("A -> {}", v.toString());
        v.setTarget("C", 2);
        v.setTarget("B", 5);
        assertEquals("A -> {B=5, C=2}", v.toString());
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testVertexNullLabel() {
        new Vertex(null);
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testVertexNegativeWeight() {
        new Vertex("A").setTarget("B", -1);
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testVertexNullTarget() {
        new Vertex("A").setTarget(null, 1);
    }
    
}
