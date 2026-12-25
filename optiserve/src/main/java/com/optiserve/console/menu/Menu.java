package com.optiserve.console.menu;

import com.optiserve.common.exception.BusinessRuleException;
import com.optiserve.common.exception.DataAccessException;
import com.optiserve.common.util.ConsoleInput;

import java.util.ArrayList;
import java.util.List;

/** A numbered list of options that repeats until the user chooses 0. */
public class Menu {

    private final String title;
    private final List<String> labels = new ArrayList<>();
    private final List<Runnable> actions = new ArrayList<>();
    private String exitLabel = "Back";

    public Menu(String title) {
        this.title = title;
    }

    public Menu add(String label, Runnable action) {
        labels.add(label);
        actions.add(action);
        return this;
    }

    /** The text of option 0, for example "Exit" or "Logout". */
    public Menu exitLabel(String exitLabel) {
        this.exitLabel = exitLabel;
        return this;
    }

    public void show() {
        while (true) {
            System.out.println("\n=== " + title + " ===");
            for (int i = 0; i < labels.size(); i++) {
                System.out.println("  " + (i + 1) + "  " + labels.get(i));
            }
            System.out.println("  0  " + exitLabel);

            int choice = ConsoleInput.menuChoice();
            if (choice == 0) {
                return;
            }
            if (choice < 1 || choice > actions.size()) {
                System.out.println("Please choose a number from the list.");
                continue;
            }
            run(actions.get(choice - 1));
        }
    }

    /** Errors are shown as one clear line; the program keeps running. */
    private void run(Runnable action) {
        try {
            action.run();
        } catch (BusinessRuleException e) {
            System.out.println("Not allowed: " + e.getMessage());
        } catch (DataAccessException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IllegalStateException e) {
            System.out.println("\nCancelled: " + e.getMessage());
        }
    }
}
