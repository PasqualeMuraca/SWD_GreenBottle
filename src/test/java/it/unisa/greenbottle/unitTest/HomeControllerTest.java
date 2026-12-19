package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unisa.greenbottle.controller.catalogoControl.HomeController;
import org.junit.jupiter.api.Test;

/**
 * Testa le view della home e della pagina about us.
 */
class HomeControllerTest {

  private final HomeController controller = new HomeController();

  @Test
  void homeRestituisceLaViewHome() {
    assertEquals("/CatalogoView/Home", controller.home());
  }

  @Test
  void aboutUsRestituisceLaViewAboutUs() {
    assertEquals("/CatalogoView/AboutUs", controller.aboutUs());
  }
}
