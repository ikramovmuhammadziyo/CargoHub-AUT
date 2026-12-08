package cargohub.ds;

/**
 * Queue scenario #1: client support tickets.
 *
 * <p><b>Why a queue?</b> Support requests must be answered in the order they
 * arrived; otherwise a client could wait forever while newer tickets jump
 * ahead. FIFO is exactly a queue, so the oldest request is handled next.</p>
 */
public final class SupportQueue extends CargoQueue<SupportQueue.Ticket> {

    /** One support ticket. */
    public static final class Ticket {
        private final String id;
        private final String clientName;
        private final String subject;

        public Ticket(String id, String clientName, String subject) {
            this.id = id;
            this.clientName = clientName;
            this.subject = subject;
        }

        public String id() {
            return id;
        }

        public String clientName() {
            return clientName;
        }

        public String subject() {
            return subject;
        }

        @Override
        public String toString() {
            return id + " from " + clientName + ": " + subject;
        }
    }

    /** Adds a ticket at the back of the line. O(1) amortised. */
    public Ticket submit(String id, String clientName, String subject) {
        if (id == null || id.isBlank() || clientName == null || clientName.isBlank()) {
            throw new IllegalArgumentException("ticket id and client name are required");
        }
        Ticket ticket = new Ticket(id.trim(), clientName.trim(),
                subject == null ? "(no subject)" : subject.trim());
        enqueue(ticket);
        return ticket;
    }

    /** Handles the oldest ticket. O(1). */
    public Ticket next() {
        return dequeue();
    }

    /** Shows the ticket that will be handled next. O(1). */
    public Ticket peekNext() {
        return peek();
    }

    /** How many clients are still waiting. O(1). */
    public int waiting() {
        return size();
    }

    public boolean hasWaiting() {
        return !isEmpty();
    }

    /** Position in the line (0 = next), or -1. O(n). */
    public int positionOf(String ticketId) {
        int position = 0;
        for (Ticket ticket : toList()) {
            if (ticket.id().equalsIgnoreCase(ticketId)) {
                return position;
            }
            position++;
        }
        return -1;
    }

    /** Drops all waiting tickets. O(n). */
    public void clearAll() {
        clear();
    }
}

/*
=====================================================================
TIME COMPLEXITY - SupportQueue
=====================================================================
submit()        : O(1) amortised. Validation plus one enqueue.
next()          : O(1). Dequeues the front ticket.
peekNext()      : O(1). Reads the front.
waiting()       : O(1).
hasWaiting()    : O(1).
positionOf()    : O(n). toList() copies n tickets, then the loop scans them.
clearAll()      : O(n). Clears every backing-array slot.
Overall: normal ticket handling is O(1), so the support desk does not slow
down as the line grows. Looking up an arbitrary ticket is O(n).

=====================================================================
SPACE COMPLEXITY - SupportQueue
=====================================================================
Main storage    : O(n) Ticket references. Each Ticket holds three strings, so
                  the payload is O(n) as well.
submit/next/
peekNext        : O(1) auxiliary.
waiting         : O(1).
positionOf()    : O(n) auxiliary because toList() builds a copy.
clearAll()      : O(1) auxiliary.
Overall: O(n) space, O(1) extra for the normal queue operations.
=====================================================================
*/
