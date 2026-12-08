package cargohub.ui.screens;

import cargohub.ds.CustomsQueue;
import cargohub.ds.DynamicArray;
import cargohub.ds.IntHistory;
import cargohub.ds.ManifestStack;
import cargohub.ds.NotificationDeque;
import cargohub.ds.RouteDeque;
import cargohub.ds.StaticRateTable;
import cargohub.ds.StaticStatusBoard;
import cargohub.ds.SupportQueue;
import cargohub.ds.UndoStack;
import cargohub.ui.AbstractScreen;

/**
 * Small demo screen for the data structures added in Step 2.
 *
 * <p>Nothing here changes the saved data; every demo builds its own sample
 * values and prints what the structure does, so it is safe to run any time.</p>
 */
public class DataStructuresScreen extends AbstractScreen {

    @Override
    public void render() {
        boolean back = false;
        while (!back) {
            printHeader("CargoHub - Data structures");
            System.out.println(" 1) Static array: shipping rate table");
            System.out.println(" 2) Static array: status counter board");
            System.out.println(" 3) Dynamic array: shipment references");
            System.out.println(" 4) Dynamic array: daily shipment counts");
            System.out.println(" 5) Stack: container manifest (LIFO)");
            System.out.println(" 6) Stack: undo history (LIFO)");
            System.out.println(" 7) Queue: support tickets (FIFO)");
            System.out.println(" 8) Queue: customs clearance (FIFO)");
            System.out.println(" 9) Deque: delivery route (both ends)");
            System.out.println("10) Deque: recent notifications (both ends)");
            System.out.println(" a) Run all demos");
            System.out.println(" b) Back");
            String cmd = prompt("> ").toLowerCase();
            switch (cmd) {
                case "1" -> { demoRateTable(); pause(); }
                case "2" -> { demoStatusBoard(); pause(); }
                case "3" -> { demoDynamicArray(); pause(); }
                case "4" -> { demoIntHistory(); pause(); }
                case "5" -> { demoManifestStack(); pause(); }
                case "6" -> { demoUndoStack(); pause(); }
                case "7" -> { demoSupportQueue(); pause(); }
                case "8" -> { demoCustomsQueue(); pause(); }
                case "9" -> { demoRouteDeque(); pause(); }
                case "10" -> { demoNotificationDeque(); pause(); }
                case "a" -> { runAll(); pause(); }
                case "b" -> back = true;
                default -> showError("Unknown option.");
            }
        }
    }

    private void runAll() {
        demoRateTable();
        demoStatusBoard();
        demoDynamicArray();
        demoIntHistory();
        demoManifestStack();
        demoUndoStack();
        demoSupportQueue();
        demoCustomsQueue();
        demoRouteDeque();
        demoNotificationDeque();
    }

    private void demoRateTable() {
        System.out.println("\n[1] Static rate table");
        StaticRateTable table = new StaticRateTable();
        table.print();
        System.out.println(" road / china-uzbekistan = " + table.rate("road", "china-uzbekistan"));
        System.out.println(" cheapest mode for china-uzbekistan = " + table.cheapestMode("china-uzbekistan"));
        System.out.println(" zone total = " + table.zoneTotal("china-uzbekistan"));
        System.out.printf(" average rate = %.2f%n", table.averageRate());
    }

    private void demoStatusBoard() {
        System.out.println("\n[2] Static status board");
        StaticStatusBoard board = new StaticStatusBoard();
        board.increment("booked");
        board.increment("booked");
        board.increment("in_transit");
        board.increment("delivered");
        for (String status : board.statuses()) {
            int count = board.count(status);
            if (count > 0) {
                System.out.printf(" %-16s %d (%.1f%%)%n", status, count, board.share(status));
            }
        }
        System.out.println(" total = " + board.total());
        System.out.println(" most common = " + board.mostCommon());
    }

    private void demoDynamicArray() {
        System.out.println("\n[3] Dynamic array of shipment references");
        DynamicArray<String> refs = new DynamicArray<>(2);
        refs.add("CH-0042");
        refs.add("CH-0043");
        refs.add("CH-0044");
        refs.add(1, "CH-0045"); // insert in the middle
        System.out.println(" values = " + join(refs));
        System.out.println(" size = " + refs.size() + ", capacity = " + refs.capacity());
        System.out.println(" get(2) = " + refs.get(2));
        System.out.println(" indexOf(CH-0044) = " + refs.indexOf("CH-0044"));
        System.out.println(" removeAt(0) = " + refs.removeAt(0));
        System.out.println(" values after remove = " + join(refs));
        System.out.println(" contains(CH-0045) = " + refs.contains("CH-0045"));
        refs.sort(String::compareTo); // O(n log n)
        System.out.println(" sorted = " + join(refs));
        refs.trimToSize();
        System.out.println(" capacity after trimToSize = " + refs.capacity());
    }

    private void demoIntHistory() {
        System.out.println("\n[4] Dynamic int history (shipments per day)");
        IntHistory history = new IntHistory();
        history.add(4);
        history.add(7);
        history.add(2);
        history.add(9);
        System.out.println(" values = " + history.size() + " days, last 2 = " + join(history.last(2)));
        System.out.println(" sum = " + history.sum());
        System.out.println(" max = " + history.max());
        System.out.printf(" average = %.2f%n", history.average());
        System.out.println(" removeAt(1) = " + history.removeAt(1) + ", size now = " + history.size());
    }

    private void demoManifestStack() {
        System.out.println("\n[5] Manifest stack - last box loaded is first out");
        ManifestStack manifest = new ManifestStack();
        manifest.load("BOX-001", 12.5);
        manifest.load("BOX-002", 8.0);
        manifest.load("BOX-003", 20.0);
        System.out.println(" boxes = " + manifest.boxCount() + ", total kg = " + manifest.totalWeight());
        System.out.println(" at the door = " + manifest.nextAtDoor());
        System.out.println(" find(BOX-002) = " + manifest.find("BOX-002"));
        System.out.println(" unloadNext() = " + manifest.unloadNext());
        System.out.println(" unload order = " + manifest.unloadAll());
        System.out.println(" empty after unload = " + manifest.isEmpty());
    }

    private void demoUndoStack() {
        System.out.println("\n[6] Undo stack - newest action is undone first");
        UndoStack undo = new UndoStack();
        undo.record("Created client CL-0001");
        undo.record("Changed phone of CL-0001");
        undo.record("Deactivated CL-0002");
        System.out.println(" canUndo = " + undo.canUndo() + ", history = " + undo.historySize());
        System.out.println(" peekLast = " + undo.peekLast());
        System.out.println(" recent(2) = " + undo.recent(2));
        System.out.println(" undo() = " + undo.undo());
        System.out.println(" history after undo = " + undo.historySize());
        undo.clearHistory();
        System.out.println(" history after clear = " + undo.historySize());
    }

    private void demoSupportQueue() {
        System.out.println("\n[7] Support queue - first request is answered first");
        SupportQueue queue = new SupportQueue();
        queue.submit("T-001", "Aziz Karimov", "Change delivery address");
        queue.submit("T-002", "Tashkent Trade", "Invoice copy");
        queue.submit("T-003", "Dilnoza", "Track shipment CH-0042");
        System.out.println(" waiting = " + queue.waiting() + ", next = " + queue.peekNext());
        System.out.println(" position of T-003 = " + queue.positionOf("T-003"));
        System.out.println(" next() = " + queue.next());
        System.out.println(" next() = " + queue.next());
        System.out.println(" waiting now = " + queue.waiting());
    }

    private void demoCustomsQueue() {
        System.out.println("\n[8] Customs queue - arrival order is kept");
        CustomsQueue queue = new CustomsQueue();
        queue.join("ch-0042");
        queue.join("CH-0043");
        queue.join("CH-0044");
        System.out.println(" pending = " + queue.pending() + ", next = " + queue.nextInLine());
        System.out.println(" contains(CH-0044) = " + queue.contains("CH-0044"));
        System.out.println(" waitAhead(CH-0044) = " + queue.waitAhead("CH-0044"));
        System.out.println(" clearNext() = " + queue.clearNext());
        System.out.println(" pending now = " + queue.pending());
    }

    private void demoRouteDeque() {
        System.out.println("\n[9] Route deque - stops change at both ends");
        RouteDeque route = new RouteDeque();
        route.addStop("Guangzhou");
        route.addStop("Almaty");
        route.addStop("Tashkent");
        route.addUrgentStop("Yiwu"); // urgent pickup at the front
        System.out.println(" route = " + route.route());
        System.out.println(" first = " + route.firstStop() + ", last = " + route.lastStop());
        System.out.println(" stops = " + route.stopCount() + ", contains Almaty = " + route.containsStop("Almaty"));
        System.out.println(" served = " + route.removeFirstStop());
        System.out.println(" cancelled = " + route.removeLastStop());
        System.out.println(" route now = " + route.route());
    }

    private void demoNotificationDeque() {
        System.out.println("\n[10] Notification deque - newest at the front, oldest dropped");
        NotificationDeque notes = new NotificationDeque(3);
        notes.push("Shipment CH-0042 booked");
        notes.push("Payment received for INV-2026-0001");
        notes.push("Client CL-0001 updated");
        notes.push("Invoice INV-2026-0002 issued"); // pushes capacity 3 over the limit
        System.out.println(" count = " + notes.count() + ", full = " + notes.isFull());
        System.out.println(" newest = " + notes.newest());
        System.out.println(" oldest = " + notes.oldest());
        System.out.println(" dropOldest() = " + notes.dropOldest());
        System.out.println(" oldest now = " + notes.oldest());
        notes.clear();
        System.out.println(" count after clear = " + notes.count());
    }

    private static String join(DynamicArray<String> values) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (String value : values) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(value);
            first = false;
        }
        return sb.append(']').toString();
    }

    private static String join(int[] values) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(values[i]);
        }
        return sb.append(']').toString();
    }
}
