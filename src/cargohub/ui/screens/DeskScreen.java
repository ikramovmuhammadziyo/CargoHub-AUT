package cargohub.ui.screens;

import cargohub.model.Client;
import cargohub.service.ClientService;
import cargohub.ui.AbstractScreen;
import cargohub.util.AuditLog;
import cargohub.util.ClientUndoStack;
import cargohub.util.DispatchBoard;
import cargohub.util.FailedLoginQueue;
import cargohub.util.RecentClientStack;
import cargohub.util.SeedData;
import cargohub.util.WelcomeCallQueue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Locale;

/**
 * Demo screen for the data-structure assignment: two static arrays, two dynamic arrays,
 * two stacks, two queues, two deques — each with at least five operations.
 */
public class DeskScreen extends AbstractScreen {

    @Override
    public void render() {
        while (true) {
            printHeader("Operations desk (arrays / stack / queue / deque)");
            System.out.println(" [1] Static arrays   — seeded emails + table headers");
            System.out.println(" [2] Dynamic arrays  — all clients + search results");
            System.out.println(" [3] Stack #1        — undo last client edit (LIFO)");
            System.out.println(" [4] Stack #2        — recently viewed clients (LIFO)");
            System.out.println(" [5] Queue #1        — failed logins (FIFO)");
            System.out.println(" [6] Queue #2        — welcome calls (FIFO)");
            System.out.println(" [7] Deque #1        — warehouse dispatch (front=urgent)");
            System.out.println(" [8] Deque #2        — audit log (front=critical)");
            System.out.println(" [b] Back");
            String cmd = prompt("> ").toLowerCase(Locale.ROOT);
            switch (cmd) {
                case "1" -> staticArrays();
                case "2" -> dynamicArrays();
                case "3" -> undoStack();
                case "4" -> recentStack();
                case "5" -> failedLoginQueue();
                case "6" -> welcomeQueue();
                case "7" -> dispatchDeque();
                case "8" -> auditDeque();
                case "b" -> {
                    return;
                }
                default -> showError("Unknown option.");
            }
        }
    }

    private void staticArrays() {
        printHeader("Static arrays");
        System.out.println(" Why static: length is fixed (3 demo emails, "
                + ClientScreen.headerCount() + " table columns).");
        System.out.println(" length() / seededCount : " + SeedData.seededCount());
        System.out.println(" index loop / isSeededEmail(admin@...): "
                + SeedData.isSeededEmail("admin@cargohub.uz"));
        System.out.println(" seededEmailAt(1)       : " + SeedData.seededEmailAt(1));
        System.out.print(" all emails             : ");
        for (int i = 0; i < SeedData.SEEDED_EMAILS.length; i++) {
            if (i > 0) {
                System.out.print(", ");
            }
            System.out.print(SeedData.SEEDED_EMAILS[i]);
        }
        System.out.println();
        System.out.println(" headerCount            : " + ClientScreen.headerCount());
        System.out.println(" headerAt(0)            : " + ClientScreen.headerAt(0));
        System.out.println(" headerIndex(\"Status\")  : " + ClientScreen.headerIndex("Status"));
        pause();
    }

    private void dynamicArrays() {
        printHeader("Dynamic arrays (ArrayList)");
        ArrayList<Client> all = ClientService.allClients();
        System.out.println(" Why dynamic: client list grows on create and shrinks on filters.");
        System.out.println(" findAll/allClients size : " + all.size());
        System.out.println(" isEmpty                 : " + all.isEmpty());
        if (!all.isEmpty()) {
            System.out.println(" get(0)                  : " + all.get(0));
        }
        ArrayList<Client> found = new ArrayList<>(ClientService.search("", "active"));
        System.out.println(" search(active) size     : " + found.size());
        if (!found.isEmpty()) {
            System.out.println(" get(0) of search        : " + found.get(0).displayName());
            found.remove(0);
            System.out.println(" remove(0) then size     : " + found.size());
        }
        found.clear();
        System.out.println(" clear() then isEmpty    : " + found.isEmpty());
        pause();
    }

    private void undoStack() {
        printHeader("Stack — undo client edits");
        System.out.println(" Why stack: last change must be the first one undone.");
        ClientUndoStack s = ClientUndoStack.get();
        System.out.println(" empty() : " + s.empty());
        System.out.println(" size()  : " + s.size());
        Client top = s.peek();
        System.out.println(" peek()  : " + (top == null ? "(none)" : top.getId() + " " + top.displayName()));
        if (top != null) {
            System.out.println(" search(" + top.getId() + ") : " + s.search(top.getId())
                    + " (1 = top of stack)");
        }
        try {
            Client undone = ClientService.undoLastEdit();
            System.out.println(" pop() via undo : " + (undone == null ? "(stack was empty)" : undone));
        } catch (IOException e) {
            showError(e.getMessage());
        }
        pause();
    }

    private void recentStack() {
        printHeader("Stack — recently viewed clients");
        System.out.println(" Why stack: Back reopens the client you viewed last.");
        RecentClientStack s = RecentClientStack.get();
        s.push("CL-DEMO");
        System.out.println(" push()  : CL-DEMO");
        System.out.println(" empty() : " + s.empty());
        System.out.println(" peek()  : " + nullSafe(s.peek()));
        System.out.println(" search(CL-DEMO) : " + s.search("CL-DEMO") + " (1 = top)");
        System.out.println(" pop()   : " + nullSafe(s.pop()));
        pause();
    }

    private void failedLoginQueue() {
        printHeader("Queue — failed logins");
        System.out.println(" Why queue: earliest failed attempt is reviewed first (FIFO).");
        FailedLoginQueue q = FailedLoginQueue.get();
        q.offer("(desk) unknown@test.com");
        System.out.println(" offer()   : queued a review item");
        System.out.println(" isEmpty() : " + q.isEmpty());
        System.out.println(" size()    : " + q.size());
        System.out.println(" peek()    : " + nullSafe(q.peek()));
        System.out.println(" poll()    : " + nullSafe(q.poll()) + "  (review + remove head)");
        pause();
    }

    private void welcomeQueue() {
        printHeader("Queue — welcome calls");
        System.out.println(" Why queue: first registered client is called first (FIFO).");
        WelcomeCallQueue q = WelcomeCallQueue.get();
        q.offer("CL-DEMO Demo client (desk)");
        System.out.println(" offer()   : queued a welcome call");
        System.out.println(" isEmpty() : " + q.isEmpty());
        System.out.println(" size()    : " + q.size());
        System.out.println(" peek()    : " + nullSafe(q.peek()));
        System.out.println(" poll()    : " + nullSafe(ClientService.processNextWelcomeCall()));
        pause();
    }

    private void dispatchDeque() {
        printHeader("Deque — warehouse dispatch");
        System.out.println(" Why deque: urgent B2B jobs enter at the front, normal B2C at the back.");
        DispatchBoard d = DispatchBoard.get();
        d.addFirst("URGENT CL-B2B Silk Road LLC");
        d.addLast("NORMAL CL-B2C Aziz");
        System.out.println(" addFirst()   : URGENT job at front");
        System.out.println(" addLast()    : NORMAL job at back");
        System.out.println(" peekFirst()  : " + nullSafe(d.peekFirst()) + "  (next to process)");
        System.out.println(" peekLast()   : " + nullSafe(d.peekLast()) + "  (last normal job)");
        System.out.println(" removeFirst(): " + nullSafe(ClientService.dispatchNextJob()));
        System.out.println(" removeLast() : " + nullSafe(ClientService.cancelLastNormalJob())
                + "  (cancel last normal)");
        pause();
    }

    private void auditDeque() {
        printHeader("Deque — audit log");
        System.out.println(" Why deque: critical events go to the front, everyday events to the back.");
        AuditLog log = AuditLog.get();
        log.addFirst("Desk: warehouse delay");
        log.addLast("Desk: daily checkpoint");
        System.out.println(" addFirst() : critical event at front");
        System.out.println(" addLast()  : info event at back");
        System.out.println(" peekFirst(): " + nullSafe(log.peekFirst()) + "  (most urgent)");
        System.out.println(" peekLast() : " + nullSafe(log.peekLast()) + "  (latest info)");
        System.out.println(" pollFirst(): " + nullSafe(log.pollFirst()) + "  (archive oldest urgent)");
        Deque<String> copy = log.snapshot();
        System.out.println(" remaining  : " + copy.size());
        pause();
    }

    private static String nullSafe(String s) {
        return s == null ? "(none)" : s;
    }
}
