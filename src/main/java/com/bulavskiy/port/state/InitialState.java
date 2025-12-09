package com.bulavskiy.port.state;

import com.bulavskiy.port.entity.Ship;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class InitialState implements ShipState {
  private static final Logger log = LogManager.getLogger();
  private final Ship ship;

  public InitialState(Ship ship) {
    this.ship = ship;
    log.debug("Ship-{} is in Initial State.", ship.getShipId());
  }

  @Override
  public void handle() {
    // Логика, выполняемая при входе в начальное состояние (здесь используется только для лога)
  }
}