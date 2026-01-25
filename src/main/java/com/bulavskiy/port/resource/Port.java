package com.bulavskiy.port.resource;

import com.bulavskiy.port.util.FileReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.TimeUnit;

public class Port {
    private static final Logger log = LogManager.getLogger(Port.class);

    private int dockQty;
    private final int maxCapacity;
    private int currentContainersQty;

    private final Lock berthLock = new ReentrantLock(true);
    private final Condition freeBerth = berthLock.newCondition();
    private final Lock storageLock = new ReentrantLock(true);

    private Port() {
        List<String> lines = FileReader.readLines("port.properties");
        int dockQtyValue = 4;
        int maxCapacityValue = 5000;
        int currentContainersQtyValue = 1000;

        for (String line : lines) {
            String[] parts = line.split("=");
            if (parts.length == 2) {
                String key = parts[0].trim();
                String value = parts[1].trim();
                try {
                    switch (key) {
                        case "dockQty":
                            dockQtyValue = Integer.parseInt(value);
                            break;
                        case "maxCapacity":
                            maxCapacityValue = Integer.parseInt(value);
                            break;
                        case "currentContainersQty":
                            currentContainersQtyValue = Integer.parseInt(value);
                            break;
                    }
                } catch (NumberFormatException e) {
                    log.warn("Invalid number format in port.properties: {}", line);
                }
            }
        }

        this.dockQty = dockQtyValue;
        this.maxCapacity = maxCapacityValue;
        this.currentContainersQty = Math.min(currentContainersQtyValue, maxCapacityValue);
        log.info("Port initialized. Docks: {}, Capacity: {}, Containers: {}", dockQty, maxCapacity, this.currentContainersQty);
    }

    private static class PortHolder {
        private static final Port INSTANCE = new Port();
    }

    public static Port getInstance() {
        return PortHolder.INSTANCE;
    }

    public void acquireBerth() throws InterruptedException {
        berthLock.lock();
        try {
            while (dockQty == 0) {
                log.info("{} waiting for free berth.", Thread.currentThread().getName());
                freeBerth.await();
            }

            dockQty--;
            log.info("{} acquired berth. Free berths: {}", Thread.currentThread().getName(), dockQty);

        } finally {
            berthLock.unlock();
        }
    }

    public void releaseBerth() throws InterruptedException {
        TimeUnit.MILLISECONDS.sleep(100);

        berthLock.lock();
        try {
            dockQty++;
            log.info("{} released berth. Free berths: {}", Thread.currentThread().getName(), dockQty);
            freeBerth.signalAll();
        } finally {
            berthLock.unlock();
        }
    }

    public int loadContainers(int amount) {
        storageLock.lock();
        try {
            int availableSpace = maxCapacity - currentContainersQty;
            int canAccept = Math.min(amount, availableSpace);

            if (canAccept > 0) {
                currentContainersQty += canAccept;
                log.info("Port: Accepted {} containers. Total: {}", canAccept, currentContainersQty);
            } else {
                log.warn("Port: Storage is full. Failed to accept {} containers.", amount);
            }
            return canAccept;
        } finally {
            storageLock.unlock();
        }
    }

    public int unloadContainers(int amount) {
        storageLock.lock();
        try {
            int canTake = Math.min(amount, currentContainersQty);
            if (canTake > 0) {
                currentContainersQty -= canTake;
                log.info("Port: Taken {} containers. Remainder: {}", canTake, currentContainersQty);
            } else {
                log.warn("Port: Storage is empty or insufficient containers. Remainder: {}", currentContainersQty);
            }
            return canTake;
        } finally {
            storageLock.unlock();
        }
    }

    public int getCurrentContainersQty() {
        return currentContainersQty;
    }

    public int getDockQty() {
        return dockQty;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }
}
