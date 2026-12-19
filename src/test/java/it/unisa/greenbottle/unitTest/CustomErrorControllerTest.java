package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unisa.greenbottle.controller.errorController.CustomErrorController;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.ui.ExtendedModelMap;

/**
 * Testa la pagina di errore personalizzata.
 */
class CustomErrorControllerTest {

  @Test
  void erroreMostraMessaggioConStatus() {
    CustomErrorController controller = new CustomErrorController();
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setAttribute("message", "Ordine non presente.");
    request.setAttribute("status", 404);
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.error(request, model);

    assertEquals("error", view);
    assertEquals("Ordine non presente.", model.getAttribute("message"));
    assertEquals(404, model.getAttribute("status"));
  }
}
