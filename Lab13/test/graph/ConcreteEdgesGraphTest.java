/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 * 
 * This class runs the GraphInstanceTest tests against ConcreteEdgesGraph, as
 * well as tests for that particular implementation.
 * 
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {
    
    /*
     * Provide a ConcreteEdgesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }
    
    /*
     * Testing ConcreteEdgesGraph...
     */
    
    // Testing strategy for ConcreteEdgesGraph.toString()
    //   graph: empty / vertices only / vertices with edges
    //   edge update and removal must be reflected
    //   vertices are printed sorted, edges in insertion order
    
    @Test
    public void testToStringEmpty() {
        assertEquals("Graph{vertices=[], edges=[]}",
                new ConcreteEdgesGraph().toString());
    }
    
    @Test
    public void testToStringVerticesOnly() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.add("B");
        g.add("A");
        assertEquals("Graph{vertices=[A, B], edges=[]}", g.toString());
    }
    
    @Test
    public void testToStringWithEdges() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.set("A", "B", 5);
        g.set("B", "C", 2);
        assertEquals("Graph{vertices=[A, B, C], edges=[A -> B (5), B -> C (2)]}",
                g.toString());
    }
    
    @Test
    public void testToStringAfterUpdateAndRemove() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.set("A", "B", 5);
        g.set("A", "B", 7);
        g.set("B", "C", 2);
        g.remove("C");
        assertEquals("Graph{vertices=[A, B], edges=[A -> B (7)]}", g.toString());
    }
    
    @Test
    public void testGraphEmptyFactoryGivesWorkingGraph() {
        Graph<String> g = Graph.empty();
        assertTrue(g.add("A"));
        assertEquals(0, g.set("A", "B", 1));
    }
    
    /*
     * Testing Edge...
     */
    
    // Testing strategy for Edge
    //   constructor: valid / null source / null target / negative weight /
    //                zero weight / large weight
    //   getSource, getTarget, getWeight: observe constructor arguments
    //   toString: format "source -> target (weight)"
    
    @Test
    public void testEdgeGetters() {
        Edge e = new Edge("A", "B", 4);
        assertEquals("A", e.getSource());
        assertEquals("B", e.getTarget());
        assertEquals(4, e.getWeight());
    }
    
    @Test
    public void testEdgeToString() {
        assertEquals("A -> B (4)", new Edge("A", "B", 4).toString());
    }
    
    @Test
    public void testEdgeSelfLoopAndZeroWeightAllowed() {
        Edge e = new Edge("A", "A", 0);
        assertEquals("A -> A (0)", e.toString());
        assertEquals(0, e.getWeight());
    }
    
    @Test
    public void testEdgeLargeWeight() {
        assertEquals(Integer.MAX_VALUE,
                new Edge("A", "B", Integer.MAX_VALUE).getWeight());
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge(null, "B", 1);
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge("A", null, 1);
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge("A", "B", -1);
    }
    
}
