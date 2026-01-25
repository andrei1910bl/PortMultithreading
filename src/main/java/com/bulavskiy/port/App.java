package com.bulavskiy.port;

import com.bulavskiy.port.entity.Ship;
import com.bulavskiy.port.resource.Port;
import com.bulavskiy.port.util.FileReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public class App {
    private static final Logger log = LogManager.getLogger(App.class);

    public static void main(String[] args) {
        Port port = Port.getInstance();

        List<Ship> ships = loadShips();
        ExecutorService executor = Executors.newFixedThreadPool(ships.size());
        List<Future<Boolean>> futures = new ArrayList<>();

        for (Ship ship : ships) {
            futures.add(executor.submit(ship));
        }

        for (Future<Boolean> future : futures) {
            try {
                future.get();
            } catch (InterruptedException | ExecutionException e) {
                log.error("Error during ship execution: {}", e.getMessage());
            }
        }

        executor.shutdown();
        try {
            executor.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        log.info("All ships have finished their task");
        log.info("Final containers Qty in Port: {}", port.getCurrentContainersQty());
    }

    private static List<Ship> loadShips() {
        List<Ship> ships = new ArrayList<>();
        List<String> lines = FileReader.readLines("ships.txt");

        for (String line : lines) {
            String[] parts = line.split(",");
            if (parts.length == 4) {
                try {
                    String name = parts[0].trim();
                    int containersToTake = Integer.parseInt(parts[1].trim());
                    int containersToLeave = Integer.parseInt(parts[2].trim());
                    int capacity = Integer.parseInt(parts[3].trim());
                    ships.add(new Ship(name, containersToTake, containersToLeave, capacity));
                } catch (NumberFormatException e) {
                    log.warn("Invalid ship data format: {}", line);
                }
            }
        }

        return ships;
    }
}
