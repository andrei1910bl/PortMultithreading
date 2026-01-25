package com.bulavskiy.port.state;

import com.bulavskiy.port.entity.Ship;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServiceState implements ShipState {
    private static final Logger log = LogManager.getLogger(ServiceState.class);
    private final Ship ship;

    public ServiceState(Ship ship) {
        this.ship = ship;
        log.debug("Ship {} is in Service State.", ship.getName());
    }

    @Override
    public void handle() {
        log.debug("Ship {} is being serviced.", ship.getName());
    }
}
