package com.optiserve;

import com.optiserve.common.db.DBConnection;
import com.optiserve.console.ConsoleRunner;

public class OptiserveApplication {

    public static void main(String[] args) {
        ConsoleRunner runner = new ConsoleRunner(new DBConnection());

        if (args.length > 0 && args[0].equals("--smoke")) {
            System.exit(runner.smokeTest() ? 0 : 1);
        }
        runner.run();
    }
}
