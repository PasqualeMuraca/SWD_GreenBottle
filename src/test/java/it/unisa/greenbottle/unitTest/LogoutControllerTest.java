package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;

import it.unisa.greenbottle.controller.accessoControl.LogoutController;
import it.unisa.greenbottle.controller.accessoControl.util.SessionAdmin;
import it.unisa.greenbottle.controller.accessoControl.util.SessionCliente;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;

/**
 * Testa il logout di cliente e admin.
 */
@ExtendWith(MockitoExtension.class)
class LogoutControllerTest {

  @Mock
  private SessionCliente sessionCliente;

  @Mock
  private SessionAdmin sessionAdmin;

  @InjectMocks
  private LogoutController controller;

  @Test
  void logoutSvuotaLeSessioniReindirizzaAllaHome() {
    MockHttpSession session = new MockHttpSession();

    String view = controller.get(session);

    assertEquals("redirect:/", view);
    verify(sessionCliente).emptyCliente();
    verify(sessionAdmin).emptyAdmin();
    assertSame(sessionCliente, session.getAttribute("sessionCliente"));
    assertSame(sessionAdmin, session.getAttribute("sessionAdmin"));
  }
}
