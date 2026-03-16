package learnpath;

import java.util.Stack;

public class UndoManager {

    private Stack<String> actions = new Stack<>();

    public void pushAction(String action) {
        actions.push(action);
    }

    public void undoLastAction() {

        if (!actions.isEmpty()) {
            System.out.println("Undoing: " + actions.pop());
        } else {
            System.out.println("No actions to undo.");
        }
    }
}