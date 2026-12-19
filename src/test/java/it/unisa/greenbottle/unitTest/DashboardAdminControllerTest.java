package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unisa.greenbottle.controller.areaPersonaleControl.DashboardAdminController;
import org.junit.jupiter.api.Test;

/**
 * Testa la view della dashboard admin.
 */
class DashboardAdminControllerTest {

  @Test
  void dashboardRestituisceLaViewAdmin() {
    DashboardAdminController controller = new DashboardAdminController();

    assertEquals("AreaPersonaleView/DashboardAdmin", controller.dashboard());
  }
}
