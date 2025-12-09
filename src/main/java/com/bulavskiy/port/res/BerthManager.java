package com.bulavskiy.port.res;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.Semaphore;

public class BerthManager {
  private static final Logger log = LogManager.getLogger();

  private final Semaphore berthSemaphore;
  private final int numberOfBerths;

  public BerthManager(int numberOfBerths) {
    this.berthSemaphore = new Semaphore(numberOfBerths, true);
    this.numberOfBerths = numberOfBerths;
  }

  private static class BerthManagerHolder {
    private static final int DEFAULT_NUMBER_OF_BERTHS = 5;

    public static final BerthManager INSTANCE = new BerthManager(DEFAULT_NUMBER_OF_BERTHS);
  }

  public static BerthManager getInstance() {
    return BerthManagerHolder.INSTANCE;
  }

  public void acquireBerth() throws InterruptedException {
    log.info("{} wait free berth", Thread.currentThread().getName());
    berthSemaphore.acquire();
    log.info("{} moored to the berth. Available berths: {}",
            Thread.currentThread().getName(), berthSemaphore.availablePermits());
  }

  public void releaseBerth(){
    berthSemaphore.release();
    log.info("{} departed from the pier. Free berths: {}",
            Thread.currentThread().getName(), berthSemaphore.availablePermits());
  }

}
