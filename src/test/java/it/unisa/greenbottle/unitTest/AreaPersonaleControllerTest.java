package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unisa.greenbottle.controller.areaPersonaleControl.AreaPersonaleController;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

/**
 * Testa la view dell'area personale.
 */
class AreaPersonaleControllerTest {

  @Test
  void areaPersonaleRestituisceLaView() {
    AreaPersonaleController controller = new AreaPersonaleController();

    String view = controller.get(new ExtendedModelMap());

    assertEquals("/AreaPersonaleView/AreaPersonale", view);
  }
}
