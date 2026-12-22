package finance.main;

import finance.ui.FinanceApplicationGui;

/**
 * Main entry point for the finance application.
 */
public class FinanceApplication {
    /**
     * Starts the Swing finance application by shifting to the GUI entry point.
     * Keeping this small launcher separate gives the project one clear main class while the
     * window setup remains in the user interface package.
     */
    public static void main(final String[] args) {
        FinanceApplicationGui.main(args);
    }
}
