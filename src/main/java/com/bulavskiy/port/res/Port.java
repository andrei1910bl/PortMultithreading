package com.bulavskiy.port.res;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Port {
  private static final Logger log = LogManager.getLogger();

  private final int maxCapacity;
  private int currentContainers;
  private final Lock storageLock = new ReentrantLock(true);

  private Port(int maxCapacity, int initialContainers){
    this.maxCapacity = maxCapacity;
    this.currentContainers = Math.min(initialContainers, maxCapacity);
    log.info("Port was initialized. Capacity: {}, Containers: {}", maxCapacity, this.currentContainers);
  }

  private static class PortHolder {
    private static final int DEFAULT_CAPACITY = 200;
    private static final int DEFAULT_INITIAL = 100;

    public static final Port INSTANCE = new Port(DEFAULT_CAPACITY, DEFAULT_INITIAL);
  }

  public static Port getInstance() {
    return PortHolder.INSTANCE;
  }

  public int unloadContainers(int amount){
    storageLock.lock();
    try {
      int canTake = Math.min(amount, currentContainers);
      if (canTake > 0) {
        currentContainers -= canTake;
        log.info("Take: {} containers. Remainder: {}.", canTake, currentContainers);
      } else {
        log.info("Storage is empty. Remainder: {}", currentContainers);
      }
      return canTake;
    }finally {
      storageLock.unlock();
    }
  }

  public int loadContainers(int amount){
    storageLock.lock();
    try{
      int availableSpace = maxCapacity - currentContainers;
      int canAccept = Math.min(amount, availableSpace);

      if(canAccept > 0){
        currentContainers += canAccept;
        log.info("Accept: {} containers. Total: {}", canAccept, currentContainers);
      }else {
        log.info("Storage is full. Failed to accept " + amount + " containers. Total: " + currentContainers);
      }
      return canAccept;
    }finally {
      storageLock.unlock();
    }
  }

  public int getMaxCapacity() {
    return maxCapacity;
  }

  public int getCurrentContainers() {
    return currentContainers;
  }
}
