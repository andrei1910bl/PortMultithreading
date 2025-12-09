package com.bulavskiy.port.entity;

import com.bulavskiy.port.res.BerthManager;
import com.bulavskiy.port.res.Port;
import com.bulavskiy.port.state.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

public class Ship implements Callable<Boolean> {

  private static final Logger log = LogManager.getLogger();

  private final int shipId;
  private final int maxCapacity;
  private int currentContainers;
  private final boolean needsLoading;

  private ShipState state;

  private final Port port = Port.getInstance();
  private final BerthManager berthManager = BerthManager.getInstance();

  public Ship(int shipId, int maxCapacity, int currentContainers, boolean needsLoading) {
    this.shipId = shipId;
    this.maxCapacity = maxCapacity;
    this.currentContainers = currentContainers;
    this.needsLoading = needsLoading;

    this.state = new InitialState(this);
    log.info("Ship {} created. Capacity: {}, Load: {}, Action: {}",
            shipId, maxCapacity, currentContainers, needsLoading ? "LOAD" : "UNLOAD");
  }

  @Override
  public Boolean call() {
    Thread.currentThread().setName("Ship-" + shipId);
    log.info("{} begins journey to port.", Thread.currentThread().getName());

    try {
      berthManager.acquireBerth();

      serveShip();

      berthManager.releaseBerth();

      setState(new FinishedState(this));
      log.info("{} completed service and left port. Remaining containers: {}",
              Thread.currentThread().getName(), currentContainers);

      return true;

    } catch (InterruptedException e) {
      log.error("{} interrupted during wait or service.", Thread.currentThread().getName());
      Thread.currentThread().interrupt();
      return false;
    } catch (Exception e) {
      log.error("{} unexpected error occurred: {}", Thread.currentThread().getName(), e.getMessage());
      return false;
    }
  }

  private void serveShip() throws InterruptedException {
    setState(new ServiceState(this));

    if (needsLoading) {
      int needed = maxCapacity - currentContainers;
      int actualLoaded = port.unloadContainers(needed);

      currentContainers += actualLoaded;
      log.info("{} LOADED {} containers. Total: {}",
              Thread.currentThread().getName(), actualLoaded, currentContainers);

    } else {
      int toUnload = currentContainers;
      int actualUnloaded = port.loadContainers(toUnload);

      currentContainers -= actualUnloaded;
      log.info("{} UNLOADED {} containers. Remaining: {}",
              Thread.currentThread().getName(), actualUnloaded, currentContainers);
    }

    TimeUnit.SECONDS.sleep(2);
  }

  public void setState(ShipState newState) {
    this.state = newState;
  }

  public int getShipId() {
    return shipId;
  }

  public int getMaxCapacity() {
    return maxCapacity;
  }

  public int getCurrentContainers() {
    return currentContainers;
  }

  public boolean isNeedsLoading() {
    return needsLoading;
  }

  public ShipState getState() {
    return state;
  }
}