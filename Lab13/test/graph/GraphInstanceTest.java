/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 * 
 * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {
    
    // Testing strategy
    //
    // add(vertex)
    //   graph state: empty / has other vertices
    //   vertex: new / already present
    //   result: true / false; observe with vertices()
    //
    // set(source, target, weight)
    //   source, target: both new / one new / both already present
    //   source == target (self loop) / source != target
    //   edge: did not exist / existed
    //   weight: 0 / positive (small) / very large (Integer.MAX_VALUE)
    //   weight 0 with: existing edge / no edge (vertices must not be created)
    //   observe with return value, vertices(), sources(), targets()
    //
    // remove(vertex)
    //   vertex: present / absent
    //   incident edges: none / only outgoing / only incoming / both
    //   other edges: unaffected
    //
    // vertices()
    //   graph: empty / several vertices
    //   result must not allow clients to change the graph
    //
    // sources(target) / targets(source)
    //   vertex: absent / present with no edges / one edge / several edges
    //   direction matters (a->b does not give b->a)
    //   weights reflect updates and removals
    //   returned map is a snapshot: changing it must not change the graph
    
    /**
     * Overridden by implementation-specific test classes.
     * 
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    private static Set<String> setOf(String... labels) {
        return new HashSet<>(Arrays.asList(labels));
    }
    
    private static Map<String, Integer> mapOf(Object... keyValues) {
        Map<String, Integer> m = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            m.put((String) keyValues[i], (Integer) keyValues[i + 1]);
        }
        return m;
    }
    
    // ---------------------------------------------------------------- creating
    
    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }
    
    @Test
    public void testTwoNewGraphsAreIndependent() {
        Graph<String> g1 = emptyInstance();
        Graph<String> g2 = emptyInstance();
        g1.add("A");
        assertEquals(Collections.emptySet(), g2.vertices());
    }
    
    // ------------------------------------------------------------ add(vertex)
    
    @Test
    public void testAddNewVertexReturnsTrue() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertEquals(setOf("A"), g.vertices());
    }
    
    @Test
    public void testAddDuplicateReturnsFalse() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse("duplicate add must return false", g.add("A"));
        assertEquals("no duplicate vertices", setOf("A"), g.vertices());
    }
    
    @Test
    public void testAddSeveralVertices() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertTrue(g.add("B"));
        assertTrue(g.add("C"));
        assertEquals(setOf("A", "B", "C"), g.vertices());
    }
    
    @Test
    public void testAddDuplicateKeepsExistingEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        assertFalse(g.add("A"));
        assertEquals(mapOf("B", 4), g.targets("A"));
    }
    
    @Test
    public void testAddEmptyStringLabel() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add(""));
        assertFalse(g.add(""));
        assertEquals(setOf(""), g.vertices());
    }
    
    // ------------------------------------------------ set(source, target, w)
    
    @Test
    public void testSetNewEdgeReturnsZeroAndAddsVertices() {
        Graph<String> g = emptyInstance();
        assertEquals("no previous edge", 0, g.set("A", "B", 5));
        assertEquals(setOf("A", "B"), g.vertices());
        assertEquals(mapOf("B", 5), g.targets("A"));
        assertEquals(mapOf("A", 5), g.sources("B"));
    }
    
    @Test
    public void testSetEdgeBetweenExistingVertices() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals(0, g.set("A", "B", 3));
        assertEquals(setOf("A", "B"), g.vertices());
        assertEquals(mapOf("B", 3), g.targets("A"));
    }
    
    @Test
    public void testSetEdgeWithOneNewVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertEquals(0, g.set("A", "B", 2));
        assertEquals(setOf("A", "B"), g.vertices());
    }
    
    @Test
    public void testSetUpdatesWeightAndReturnsPrevious() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals("previous weight", 5, g.set("A", "B", 9));
        assertEquals(mapOf("B", 9), g.targets("A"));
        assertEquals(mapOf("A", 9), g.sources("B"));
        assertEquals("still only two vertices", setOf("A", "B"), g.vertices());
    }
    
    @Test
    public void testSetSameWeightAgain() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals(5, g.set("A", "B", 5));
        assertEquals(mapOf("B", 5), g.targets("A"));
    }
    
    @Test
    public void testSetZeroRemovesExistingEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 7);
        assertEquals("previous weight", 7, g.set("A", "B", 0));
        assertEquals(Collections.emptyMap(), g.targets("A"));
        assertEquals(Collections.emptyMap(), g.sources("B"));
        assertEquals("vertices stay", setOf("A", "B"), g.vertices());
    }
    
    @Test
    public void testSetZeroOnMissingEdgeBetweenExistingVertices() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals(0, g.set("A", "B", 0));
        assertEquals(setOf("A", "B"), g.vertices());
        assertTrue(g.targets("A").isEmpty());
    }
    
    @Test
    public void testSetZeroOnMissingVerticesDoesNotAddThem() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "B", 0));
        assertEquals("graph must not be modified",
                Collections.emptySet(), g.vertices());
    }
    
    @Test
    public void testSetZeroTwiceReturnsZeroSecondTime() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        assertEquals(4, g.set("A", "B", 0));
        assertEquals(0, g.set("A", "B", 0));
    }
    
    @Test
    public void testSetAfterRemovalActsLikeNewEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        g.set("A", "B", 0);
        assertEquals(0, g.set("A", "B", 6));
        assertEquals(mapOf("B", 6), g.targets("A"));
    }
    
    @Test
    public void testSetSelfLoop() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "A", 3));
        assertEquals(setOf("A"), g.vertices());
        assertEquals(mapOf("A", 3), g.targets("A"));
        assertEquals(mapOf("A", 3), g.sources("A"));
    }
    
    @Test
    public void testSetIsDirected() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        assertEquals(0, g.set("B", "A", 2));
        assertEquals("A->B unchanged", mapOf("B", 1), g.targets("A"));
        assertEquals("B->A separate", mapOf("A", 2), g.targets("B"));
    }
    
    @Test
    public void testSetLargeWeight() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", Integer.MAX_VALUE);
        assertEquals(mapOf("B", Integer.MAX_VALUE), g.targets("A"));
    }
    
    // ---------------------------------------------------------- remove(vertex)
    
    @Test
    public void testRemoveExistingVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertTrue(g.remove("A"));
        assertEquals(setOf("B"), g.vertices());
    }
    
    @Test
    public void testRemoveAbsentVertexReturnsFalse() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse(g.remove("Z"));
        assertEquals(setOf("A"), g.vertices());
    }
    
    @Test
    public void testRemoveFromEmptyGraph() {
        assertFalse(emptyInstance().remove("A"));
    }
    
    @Test
    public void testRemoveTwiceReturnsFalseSecondTime() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.remove("A"));
        assertFalse(g.remove("A"));
    }
    
    @Test
    public void testRemoveDeletesOutgoingEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.remove("A");
        assertEquals(setOf("B"), g.vertices());
        assertEquals(Collections.emptyMap(), g.sources("B"));
    }
    
    @Test
    public void testRemoveDeletesIncomingEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.remove("B");
        assertEquals(setOf("A"), g.vertices());
        assertEquals(Collections.emptyMap(), g.targets("A"));
    }
    
    @Test
    public void testRemoveDeletesSelfLoop() {
        Graph<String> g = emptyInstance();
        g.set("A", "A", 2);
        assertTrue(g.remove("A"));
        assertEquals(Collections.emptySet(), g.vertices());
    }
    
    @Test
    public void testRemoveLeavesOtherEdgesAlone() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("B", "C", 2);
        g.set("C", "A", 3);
        g.remove("B");
        assertEquals(setOf("A", "C"), g.vertices());
        assertEquals(mapOf("A", 3), g.targets("C"));
        assertEquals(mapOf("C", 3), g.sources("A"));
        assertTrue(g.targets("A").isEmpty());
    }
    
    @Test
    public void testRemovedVertexCanBeReaddedWithoutOldEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("B", "A", 2);
        g.remove("A");
        assertTrue(g.add("A"));
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("A").isEmpty());
        assertTrue(g.targets("B").isEmpty());
    }
    
    // -------------------------------------------------------------- vertices()
    
    @Test
    public void testVerticesReflectsAllAdds() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.set("B", "C", 1);
        assertEquals(setOf("A", "B", "C"), g.vertices());
    }
    
    @Test
    public void testVerticesResultCannotChangeGraph() {
        Graph<String> g = emptyInstance();
        g.add("A");
        Set<String> view = g.vertices();
        try {
            view.add("HACKED");
        } catch (UnsupportedOperationException expected) {
            // fine: the set is unmodifiable
        }
        try {
            view.remove("A");
        } catch (UnsupportedOperationException expected) {
            // fine
        }
        assertEquals("graph must be unaffected", setOf("A"), g.vertices());
    }
    
    // ------------------------------------------------------ sources / targets
    
    @Test
    public void testSourcesAndTargetsOfAbsentVertexAreEmpty() {
        Graph<String> g = emptyInstance();
        assertEquals(Collections.emptyMap(), g.sources("Z"));
        assertEquals(Collections.emptyMap(), g.targets("Z"));
    }
    
    @Test
    public void testSourcesAndTargetsOfIsolatedVertexAreEmpty() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertEquals(Collections.emptyMap(), g.sources("A"));
        assertEquals(Collections.emptyMap(), g.targets("A"));
    }
    
    @Test
    public void testSourcesWithSeveralIncomingEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "T", 1);
        g.set("B", "T", 2);
        g.set("C", "T", 3);
        g.set("T", "A", 9); // outgoing edge must not show up
        assertEquals(mapOf("A", 1, "B", 2, "C", 3), g.sources("T"));
    }
    
    @Test
    public void testTargetsWithSeveralOutgoingEdges() {
        Graph<String> g = emptyInstance();
        g.set("S", "A", 1);
        g.set("S", "B", 2);
        g.set("S", "C", 3);
        g.set("A", "S", 9); // incoming edge must not show up
        assertEquals(mapOf("A", 1, "B", 2, "C", 3), g.targets("S"));
    }
    
    @Test
    public void testSourcesAndTargetsOnlyOfThatVertex() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("C", "D", 2);
        assertEquals(mapOf("A", 1), g.sources("B"));
        assertEquals(mapOf("D", 2), g.targets("C"));
        assertTrue(g.sources("A").isEmpty());
        assertTrue(g.targets("B").isEmpty());
    }
    
    @Test
    public void testSourcesAndTargetsReflectUpdatesAndRemovals() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("C", "B", 2);
        g.set("A", "B", 8);
        g.set("C", "B", 0);
        assertEquals(mapOf("A", 8), g.sources("B"));
        assertEquals(mapOf("B", 8), g.targets("A"));
        assertTrue(g.targets("C").isEmpty());
    }
    
    @Test
    public void testReturnedMapsAreSnapshots() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        try {
            g.targets("A").put("X", 5);
        } catch (UnsupportedOperationException expected) {
            // fine
        }
        try {
            g.sources("B").clear();
        } catch (UnsupportedOperationException expected) {
            // fine
        }
        assertEquals(mapOf("B", 1), g.targets("A"));
        assertEquals(mapOf("A", 1), g.sources("B"));
        assertEquals(setOf("A", "B"), g.vertices());
    }
    
    @Test
    public void testMapsAreNotLiveViews() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        Map<String, Integer> before = g.targets("A");
        g.set("A", "C", 2);
        assertEquals("earlier result must not change", mapOf("B", 1), before);
    }
    
    // ----------------------------------------------------------- bigger graph
    
    @Test
    public void testSmallCombinedScenario() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        g.set("B", "C", 4);
        g.set("A", "C", 5);
        g.add("D");
        assertEquals(setOf("A", "B", "C", "D"), g.vertices());
        assertEquals(mapOf("B", 3, "C", 5), g.targets("A"));
        assertEquals(mapOf("A", 5, "B", 4), g.sources("C"));
        assertEquals(3, g.set("A", "B", 0));
        assertTrue(g.remove("C"));
        assertEquals(setOf("A", "B", "D"), g.vertices());
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("B").isEmpty());
    }
    
}
