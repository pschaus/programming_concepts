package algorithms;

import org.javagrader.Grade;
import org.javagrader.GradeFeedback;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.*;

@Grade
public class VARIncidentTimelineTest {

    @Test
    @Grade(value = 1, cpuTimeout = 1000)
    public void testSortedByMinuteThenInsertionOrder() {
        VARIncidentTimeline timeline = new VARIncidentTimeline();

        // Insert in non-chronological order
        timeline.recordEvent(50, VARIncidentTimeline.EventType.GOAL, "Goal at 50");
        timeline.recordEvent(20, VARIncidentTimeline.EventType.YELLOW_CARD, "Yellow at 20");
        timeline.recordEvent(20, VARIncidentTimeline.EventType.RED_CARD, "Red at 20 - inserted second");
        timeline.recordEvent(30, VARIncidentTimeline.EventType.GOAL, "Goal at 30");
        timeline.recordEvent(20, VARIncidentTimeline.EventType.VAR_CHECK, "VAR at 20 - inserted third");

        // Verify events are sorted by minute first
        assertEquals(20, timeline.getEvent(0).minute);
        assertEquals(20, timeline.getEvent(1).minute);
        assertEquals(20, timeline.getEvent(2).minute);
        assertEquals(30, timeline.getEvent(3).minute);
        assertEquals(50, timeline.getEvent(4).minute);

        // Verify insertion order is preserved for same minute
        assertEquals("Yellow at 20", timeline.getEvent(0).details);
        assertEquals("Red at 20 - inserted second", timeline.getEvent(1).details);
        assertEquals("VAR at 20 - inserted third", timeline.getEvent(2).details);
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1000)
    public void testRecordAndRetrieveChronologically() {
        VARIncidentTimeline timeline = new VARIncidentTimeline();
        assertTrue(timeline.isEmpty());
        assertEquals(0, timeline.size());

        timeline.recordEvent(45, VARIncidentTimeline.EventType.GOAL, "Goal 1");
        timeline.recordEvent(15, VARIncidentTimeline.EventType.YELLOW_CARD, "Card 1");
        timeline.recordEvent(30, VARIncidentTimeline.EventType.RED_CARD, "Card 2");

        assertEquals(3, timeline.size());
        assertEquals(15, timeline.getEvent(0).minute);
        assertEquals(30, timeline.getEvent(1).minute);
        assertEquals(45, timeline.getEvent(2).minute);
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1000)
    public void testCountEventsInRange() {
        VARIncidentTimeline timeline = new VARIncidentTimeline();

        timeline.recordEvent(11, VARIncidentTimeline.EventType.GOAL, "G1");
        timeline.recordEvent(22, VARIncidentTimeline.EventType.GOAL, "G2");
        timeline.recordEvent(27, VARIncidentTimeline.EventType.YELLOW_CARD, "Y1");
        timeline.recordEvent(33, VARIncidentTimeline.EventType.GOAL, "G3");
        timeline.recordEvent(45, VARIncidentTimeline.EventType.RED_CARD, "R1");

        assertEquals(3, timeline.countEventsInRange(11, 33, VARIncidentTimeline.EventType.GOAL));
        assertEquals(2, timeline.countEventsInRange(22, 33, VARIncidentTimeline.EventType.GOAL));
        assertEquals(1, timeline.countEventsInRange(27, 38, VARIncidentTimeline.EventType.YELLOW_CARD));
        assertEquals(0, timeline.countEventsInRange(11, 33, VARIncidentTimeline.EventType.RED_CARD));
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1000)
    public void testCountExactBoundaries() {
        VARIncidentTimeline timeline = new VARIncidentTimeline();

        timeline.recordEvent(23, VARIncidentTimeline.EventType.GOAL, "G1");
        timeline.recordEvent(23, VARIncidentTimeline.EventType.GOAL, "G2");
        timeline.recordEvent(23, VARIncidentTimeline.EventType.GOAL, "G3");

        assertEquals(3, timeline.countEventsInRange(23, 23, VARIncidentTimeline.EventType.GOAL));
        assertEquals(3, timeline.countEventsInRange(12, 32, VARIncidentTimeline.EventType.GOAL));
        assertEquals(0, timeline.countEventsInRange(12, 22, VARIncidentTimeline.EventType.GOAL));
        assertEquals(0, timeline.countEventsInRange(24, 32, VARIncidentTimeline.EventType.GOAL));
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1000)
    public void testCountMultipleTypes() {
        VARIncidentTimeline timeline = new VARIncidentTimeline();

        timeline.recordEvent(17, VARIncidentTimeline.EventType.GOAL, "G1");
        timeline.recordEvent(23, VARIncidentTimeline.EventType.YELLOW_CARD, "Y1");
        timeline.recordEvent(28, VARIncidentTimeline.EventType.RED_CARD, "R1");
        timeline.recordEvent(34, VARIncidentTimeline.EventType.GOAL, "G2");

        assertEquals(2, timeline.countEventsInRange(12, 38, VARIncidentTimeline.EventType.GOAL));
        assertEquals(1, timeline.countEventsInRange(12, 38, VARIncidentTimeline.EventType.YELLOW_CARD));
        assertEquals(1, timeline.countEventsInRange(12, 38, VARIncidentTimeline.EventType.RED_CARD));
        assertEquals(0, timeline.countEventsInRange(12, 38, VARIncidentTimeline.EventType.VAR_CHECK));
    }


    @Test
    @Grade(value = 1, cpuTimeout = 1000)
    public void testGetEventOutOfBounds() {
        VARIncidentTimeline timeline = new VARIncidentTimeline();
        timeline.recordEvent(10, VARIncidentTimeline.EventType.GOAL, "Event");

        assertThrows(IndexOutOfBoundsException.class, () -> timeline.getEvent(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> timeline.getEvent(1));
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1000)
    public void testIterator() {
        VARIncidentTimeline timeline = new VARIncidentTimeline();

        timeline.recordEvent(20, VARIncidentTimeline.EventType.VAR_CHECK, "Check A");
        timeline.recordEvent(20, VARIncidentTimeline.EventType.VAR_CHECK, "Check B");
        timeline.recordEvent(50, VARIncidentTimeline.EventType.GOAL, "Goal");

        int count = 0;
        for (VARIncidentTimeline.EventNode node : timeline) {
            count++;
            assertTrue(node.minute >= 20 && node.minute <= 50);
        }
        assertEquals(3, count);
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @GradeFeedback(message = "Time complexity: recordEvent and countEventsInRange should be O(n).")
    public void testComplexity() {
        int n = 120;
        VARIncidentTimeline timeline = new VARIncidentTimeline();

        for (int i = 1; i <= n; i++) {
            timeline.recordEvent(i, VARIncidentTimeline.EventType.GOAL, "Event " + i);
        }
        assertEquals(n, timeline.size());

        for (int i = 0; i < n; i++) {
            assertEquals(i + 1, timeline.getEvent(i).minute);
        }

        assertEquals(n, timeline.countEventsInRange(1, n, VARIncidentTimeline.EventType.GOAL));
        assertEquals(n / 2, timeline.countEventsInRange(1, n / 2, VARIncidentTimeline.EventType.GOAL));
        assertEquals(0, timeline.countEventsInRange(1, n, VARIncidentTimeline.EventType.RED_CARD));
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1000)
    public void testUsesLinkedListStructure() {
        // Verify the implementation uses a singly linked list with next pointers
        VARIncidentTimeline timeline = new VARIncidentTimeline();

        timeline.recordEvent(10, VARIncidentTimeline.EventType.GOAL, "Goal 1");
        timeline.recordEvent(20, VARIncidentTimeline.EventType.YELLOW_CARD, "Card 1");
        timeline.recordEvent(30, VARIncidentTimeline.EventType.RED_CARD, "Card 2");

        // Traverse using the linked list next pointers
        VARIncidentTimeline.EventNode node = timeline.getEvent(0);
        assertNotNull(node, "First event should not be null");
        assertEquals(10, node.minute);
        assertEquals("Goal 1", node.details);

        // Walk through next pointers
        node = node.next;
        assertNotNull(node, "Second event should be reachable via next pointer");
        assertEquals(20, node.minute);
        assertEquals("Card 1", node.details);

        node = node.next;
        assertNotNull(node, "Third event should be reachable via next pointer");
        assertEquals(30, node.minute);
        assertEquals("Card 2", node.details);

        // Last node should have null next
        node = node.next;
        assertNull(node, "Last event's next pointer should be null");
    }

    @Test
    @Grade(value = 1, cpuTimeout = 1000)
    public void testIteratorUsesLinkedListTraversal() {
        // Verify iterator traverses the linked list correctly
        VARIncidentTimeline timeline = new VARIncidentTimeline();

        timeline.recordEvent(5, VARIncidentTimeline.EventType.VAR_CHECK, "Check A");
        timeline.recordEvent(15, VARIncidentTimeline.EventType.GOAL, "Goal");
        timeline.recordEvent(25, VARIncidentTimeline.EventType.PENALTY, "Penalty");

        // Iterator should traverse via linked list
        java.util.Iterator<VARIncidentTimeline.EventNode> iterator = timeline.iterator();

        VARIncidentTimeline.EventNode node1 = iterator.next();
        assertEquals(5, node1.minute);

        VARIncidentTimeline.EventNode node2 = iterator.next();
        assertEquals(15, node2.minute);

        // Verify node2 is the next of node1 via the linked list
        assertSame(node2, node1.next, "Iterator should follow the linked list next pointers");

        VARIncidentTimeline.EventNode node3 = iterator.next();
        assertEquals(25, node3.minute);
        assertSame(node3, node2.next, "Iterator should follow the linked list next pointers");

        assertFalse(iterator.hasNext());
        assertNull(node3.next, "Last node's next should be null");
    }
}
