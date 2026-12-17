package shelfwise.ui;

import shelfwise.io.StateFileException;
import shelfwise.io.StateFileService;
import shelfwise.model.DefaultCatalog;
import shelfwise.service.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        EventLog<LogEntry> log = new EventLog<>();
        InventoryManager inventory = new InventoryManager(DefaultCatalog.getBooks(), new BigDecimal("300.00"));
        RequestQueue queue = new RequestQueue();
        RequestProcessor processor = new RequestProcessor(inventory, queue, log);
        StateFileService files = new StateFileService();

        if (args.length > 0) {
            try {
                files.load(files.pathOf(args[0]), inventory, queue);
                log.add(new LogEntry(LocalDateTime.now(), LogLevel.INFO, "State loaded from " + args[0]));
                System.out.println("State loaded from " + args[0]);
            } catch (StateFileException ex) {
                System.out.println("Could not load '" + args[0] + "': " + ex.getMessage());
                System.out.println("Starting with the default catalog and budget.");
                log.add(new LogEntry(LocalDateTime.now(), LogLevel.ERROR, "Startup load failed: " + ex.getMessage()));
            }
        }

        RequestGenerator generator = new RequestGenerator(queue, DefaultCatalog.getBooks(), log);
        Thread generatorThread = new Thread(generator, "request-generator");
        generatorThread.setDaemon(true);
        generatorThread.start();

        try (Scanner in = new Scanner(System.in)) {
            new ConsoleMenu(inventory, queue, processor, log, new StatisticsService(), files, in).run();
        } finally {
            generator.stop();
            generatorThread.interrupt();
        }
    }
}
