package com.bulavskiy.port.state;

import com.bulavskiy.port.entity.Ship;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class InitialState implements ShipState {
    private static final Logger log = LogManager.getLogger(InitialState.class);
    private final Ship ship;

    public InitialState(Ship ship) {
        this.ship = ship;
        log.debug("Ship {} is in Initial State.", ship.getName());
    }

    @Override
    public void handle() {
        log.debug("Ship {} requesting berth.", ship.getName());
    }
}
