package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.accessoControl.LoginController;
import it.unisa.greenbottle.controller.accessoControl.form.LoginForm;
import it.unisa.greenbottle.controller.accessoControl.util.EncryptorUtil;
import it.unisa.greenbottle.controller.accessoControl.util.SessionCliente;
import it.unisa.greenbottle.storage.accessoStorage.dao.ClienteDao;
import it.unisa.greenbottle.storage.accessoStorage.entity.Cliente;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BindingResult;

@ExtendWith(MockitoExtension.class)
class LoginControllerTest {

  @Mock
  private ClienteDao clienteDao;

  @Mock
  private SessionCliente sessionCliente;

  @Mock
  private BindingResult bindingResult;

  @InjectMocks
  private LoginController controller;

  @Test
  void getRestituisceLaPaginaDiLoginCliente() {
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(new LoginForm("cliente@example.com", "Password1!"), model);

    assertEquals("/AccessoView/Login", view);
    assertEquals("/login", model.getAttribute("nameLogin"));
  }

  @Test
  void credenzialiValideApronoLaSessioneCliente() {
    String password = "Password1!";
    Cliente cliente = new Cliente("cliente@example.com", EncryptorUtil.encrypt(password),
        "Mario", "Rossi", 0, 0, null, null);
    when(clienteDao.findClienteByEmail(cliente.getEmail())).thenReturn(Optional.of(cliente));
    HttpSession session = new MockHttpSession();
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.post(new LoginForm(cliente.getEmail(), password), bindingResult, model,
        session);

    assertEquals("redirect:/areaPersonale", view);
    assertEquals(true, model.getAttribute("correctPassword"));
    assertSame(sessionCliente, session.getAttribute("sessionCliente"));
    verify(sessionCliente).setCliente(cliente);
  }

  @Test
  void emailNonPresenteNonAutentica() {
    when(clienteDao.findClienteByEmail("missing@example.com")).thenReturn(Optional.empty());
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.post(new LoginForm("missing@example.com", "Password1!"),
        bindingResult, model, new MockHttpSession());

    assertEquals("/AccessoView/Login", view);
    assertEquals(false, model.getAttribute("existsEmail"));
    verify(sessionCliente, never()).setCliente(org.mockito.ArgumentMatchers.any());
  }

  @Test
  void passwordErrataNonAutentica() {
    Cliente cliente = new Cliente("cliente@example.com", EncryptorUtil.encrypt("Password1!"),
        "Mario", "Rossi", 0, 0, null, null);
    when(clienteDao.findClienteByEmail(cliente.getEmail())).thenReturn(Optional.of(cliente));
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.post(new LoginForm(cliente.getEmail(), "WrongPass1!"), bindingResult,
        model, new MockHttpSession());

    assertEquals("/AccessoView/Login", view);
    assertEquals(false, model.getAttribute("correctPassword"));
    verify(sessionCliente, never()).setCliente(org.mockito.ArgumentMatchers.any());
  }

  @Test
  void datiNonValidiNonInterroganoIlDao() {
    when(bindingResult.hasErrors()).thenReturn(true);

    String view = controller.post(new LoginForm("non-valida", "corta"), bindingResult,
        new ExtendedModelMap(), new MockHttpSession());

    assertEquals("/AccessoView/Login", view);
    verify(clienteDao, never()).findClienteByEmail(org.mockito.ArgumentMatchers.any());
  }
}
