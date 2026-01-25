package com.bulavskiy.port.state;

import com.bulavskiy.port.entity.Ship;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FinishedState implements ShipState {
    private static final Logger log = LogManager.getLogger(FinishedState.class);
    private final Ship ship;

    public FinishedState(Ship ship) {
        this.ship = ship;
        log.debug("Ship {} is in Finished State.", ship.getName());
    }

    @Override
    public void handle() {
        log.debug("Ship {} has finished service.", ship.getName());
    }
}
