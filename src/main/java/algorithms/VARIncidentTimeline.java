package algorithms;

/**
 * Complete the implementation of the methods below in VARIncidentTimeline.
 *
 * VARIncidentTimeline models the timeline of VAR (Video Assistant Referee)
 * events during a football match (e.g., a World Cup match).
 *
 * The timeline is implemented using only a singly linked list. The head of
 * the list represents the earliest event.
 *
 * New events are added through recordEvent(...).
 *
 * Rules:
 * - Events are ordered chronologically by minute.
 * - Multiple events may occur at the same minute; all of them must be kept.
 * - For events occurring at the same minute, their original insertion order
 *   must be preserved (stable ordering).
 * - Therefore, a newly recorded event at minute M must be inserted after all
 *   events already recorded at minute M.
 *
 * Constraints:
 * - Do not use Java collections (e.g., List, ArrayList, LinkedList, Map, Set).
 * - The timeline must always remain sorted by minute.
 * - The relative order of events with the same minute must never change.
 *
 * Target complexities:
 * - recordEvent(...): O(n)
 * - countEventsInRange(...): O(n)
 *
 * where n is the number of events currently in the timeline.
 */
public class VARIncidentTimeline implements Iterable<VARIncidentTimeline.EventNode> {

    private EventNode head; // head of the list (first event)
    private int size; // number of events stored in the list

    public VARIncidentTimeline() {
        // TODO
        // BEGIN STRIP
        head = null;
        size = 0;
        // END STRIP
    }

    public enum EventType {
        GOAL,
        YELLOW_CARD,
        RED_CARD,
        VAR_CHECK,
        PENALTY
    }

    /**
     * Linked node storing one match event.
     */
    public static class EventNode {
        int minute;
        EventType type;
        String details;
        EventNode next;

        public EventNode(int minute, EventType type, String details) {
            this.minute = minute;
            this.type = type;
            this.details = details;
            this.next = null;
        }
    }

    /**
     * Records an event in the timeline.
     * The timeline maintains chronological order: events are sorted by minute first.
     * For events at the same minute, insertion order is preserved.
     *
     * @param minute minute in match time (0..130)
     * @param type event type
     * @param details textual details for officials
     */
    public void recordEvent(int minute, EventType type, String details) {
        // TODO: Record event chronologically
        // BEGIN STRIP
        EventNode newEvent = new EventNode(minute, type, details);

        // IMPORTANT: Maintain sorted order by minute (ascending).
        // For multiple events at the same minute, preserve insertion order (stable insertion).
        if (isEmpty() || minute < head.minute) {
            // Insert at head: event is earlier than all existing events
            newEvent.next = head;
            head = newEvent;
        } else {
            // Find insertion point: traverse until we find an event with minute > our minute
            EventNode current = head;
            // Use <= to preserve insertion order for same-minute events
            while (current.next != null && current.next.minute <= minute) {
                current = current.next;
            }
            newEvent.next = current.next;
            current.next = newEvent;
        }

        size++;
        // END STRIP
    }

    /**
     * Counts events of a given type within a minute interval [startMinute, endMinute].
     * Exploits the sorted order of events by minute for efficiency.
     *
     * Includes events at both startMinute and endMinute (inclusive).
     *
     * @param startMinute start of interval (inclusive)
     * @param endMinute end of interval (inclusive)
     * @param type type to match
     * @return count of matching events in the interval
     */
    public int countEventsInRange(int startMinute, int endMinute, EventType type) {
        // TODO: Count events of given type within [startMinute, endMinute]
        // Exploit sorted order: can stop early when minute > endMinute
        // STUDENT return 0;
        // BEGIN STRIP
        int count = 0;
        EventNode current = head;
        // Traverse in sorted order; stop when we exceed the range
        while (current != null && current.minute <= endMinute) {
            if (current.minute >= startMinute && current.type == type) {
                count++;
            }
            current = current.next;
        }
        return count;
        // END STRIP
    }

    /**
     * @return true if the timeline is empty
     */
    public boolean isEmpty() {
        // TODO: modify if required
        // STUDENT return false;
        // BEGIN STRIP
        return head == null;
        // END STRIP
    }

    /**
     * @return the number of events in the timeline
     */
    public int size() {
        // TODO: modify if required
        // STUDENT return -1;
        // BEGIN STRIP
        return size;
        // END STRIP
    }

    /**
     * Gets the event at a specific position in the timeline
     * @param index the position (0-based)
     * @return the EventNode at the specified position
     * @throws IndexOutOfBoundsException if index is out of bounds
     */
    public EventNode getEvent(int index) {
        // TODO: modify if required
        // STUDENT return null;
        // BEGIN STRIP
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        EventNode current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current;
        // END STRIP
    }

    /**
     * Iterates over events from oldest to newest (chronological order).
     * You can assume that no event is recorded during the lifetime of the iterator.
     */
    @Override
    public java.util.Iterator<EventNode> iterator() {
        // TODO: modify if required
        // STUDENT return null;
        // BEGIN STRIP
        return new java.util.Iterator<EventNode>() {
            private EventNode current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public EventNode next() {
                if (current == null) {
                    throw new java.util.NoSuchElementException("No more events");
                }
                EventNode result = current;
                current = current.next;
                return result;
            }
        };
        // END STRIP
    }
}
