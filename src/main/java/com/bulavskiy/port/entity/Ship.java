package com.bulavskiy.port.entity;

import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.bulavskiy.port.resource.Port;
import com.bulavskiy.port.state.FinishedState;
import com.bulavskiy.port.state.InitialState;
import com.bulavskiy.port.state.ServiceState;
import com.bulavskiy.port.state.ShipState;

public class Ship implements Callable<Boolean> {
    private static final Logger log = LogManager.getLogger(Ship.class);

    private final Port port = Port.getInstance();
    private final String name;
    private final int capacity;
    private int currentContainers;
    private int containersToTake;
    private int containersToLeave;
    private ShipState state;

    public Ship(String name, int containersToTake, int containersToLeave, int capacity) {
        this.name = name;
        this.containersToTake = containersToTake;
        this.containersToLeave = containersToLeave;
        this.capacity = capacity;
        this.currentContainers = containersToLeave;
        this.state = new InitialState(this);
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getCurrentContainers() {
        return currentContainers;
    }

    public void setState(ShipState state) {
        this.state = state;
    }

    @Override
    public Boolean call() {
        Thread.currentThread().setName(this.name);
        state.handle();
        log.info("{} starts task (Take: {}, Leave: {}, Capacity: {}).", name, containersToTake, containersToLeave, capacity);

        try {
            port.acquireBerth();
            setState(new ServiceState(this));
            state.handle();

            while (containersToTake > 0 || containersToLeave > 0) {
                boolean isChanged = false;

                if (containersToLeave > 0 && currentContainers > 0) {
                    int actualUnloaded = port.loadContainers(1);
                    if (actualUnloaded > 0) {
                        containersToLeave -= actualUnloaded;
                        currentContainers -= actualUnloaded;
                        isChanged = true;
                    }
                } else if (containersToTake > 0 && currentContainers < capacity) {
                    int actualLoaded = port.unloadContainers(1);
                    if (actualLoaded > 0) {
                        containersToTake -= actualLoaded;
                        currentContainers += actualLoaded;
                        isChanged = true;
                    }
                }

                if (isChanged) {
                    TimeUnit.MILLISECONDS.sleep(10);
                } else {
                    break;
                }
            }

            setState(new FinishedState(this));
            state.handle();
            log.info("{} finished task. Containers remaining to take: {}, to leave: {}", name, containersToTake, containersToLeave);

            port.releaseBerth();
            return true;

        } catch (InterruptedException e) {
            log.error("{} was interrupted.", name);
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
