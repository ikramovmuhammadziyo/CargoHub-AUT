package cargohub.ds;

import java.util.ArrayList;
import java.util.List;

/**
 * Stack scenario #2: undoing the last change in a screen.
 *
 * <p><b>Why a stack?</b> Undo always reverses the most recent action. If a user
 * edits three clients and presses undo, the third edit should be reverted first.
 * That is LIFO, so a stack is the natural structure. A queue would undo the
 * oldest action first, which is not what users expect.</p>
 */
public final class UndoStack extends CargoStack<String> {

    /** Records one action that can still be undone. O(1) amortised. */
    public void record(String action) {
        if (action == null || action.isBlank()) {
            return;
        }
        push(action.trim());
    }

    /** Reverts the newest action and returns its description. O(1). */
    public String undo() {
        return pop();
    }

    /** Shows what undo() would revert. O(1). */
    public String peekLast() {
        return peek();
    }

    public boolean canUndo() {
        return !isEmpty();
    }

    public int historySize() {
        return size();
    }

    /** Throws the whole undo history away. O(n). */
    public void clearHistory() {
        clear();
    }

    /**
     * Newest-first list of the last {@code n} actions. O(k) time and space
     * where k = min(n, size).
     */
    public List<String> recent(int n) {
        List<String> all = snapshot();
        int count = Math.min(Math.max(n, 0), all.size());
        List<String> result = new ArrayList<>(count);
        for (int i = all.size() - 1; i >= all.size() - count; i--) {
            result.add(all.get(i));
        }
        return result;
    }
}

/*
=====================================================================
TIME COMPLEXITY - UndoStack
=====================================================================
record()        : O(1) amortised. Validation plus one push.
undo()          : O(1). Pops the newest action.
peekLast()      : O(1). Reads the top.
canUndo()       : O(1). checks isEmpty().
historySize()   : O(1).
clearHistory()  : O(n). Clears every stored slot.
recent(n)       : O(k + n) = O(n) because snapshot() copies the whole stack,
                  then only k entries are read. With k <= n this is O(n).
Overall: the undo/record pair is O(1), which is the point of the structure.
Only bulk inspection is O(n).

=====================================================================
SPACE COMPLEXITY - UndoStack
=====================================================================
Main storage    : O(n) strings (each action).
record/undo/
peekLast        : O(1) auxiliary.
clearHistory    : O(1) auxiliary.
recent(n)       : O(n) auxiliary for the snapshot plus O(k) for the result.
Overall: O(n) for the history, O(1) extra for the normal undo operations. If
the history must be bounded, the caller can trim it; this class keeps all
actions because the demo is small.
=====================================================================
*/
