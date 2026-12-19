package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.accessoControl.LoginAdminController;
import it.unisa.greenbottle.controller.accessoControl.form.LoginForm;
import it.unisa.greenbottle.controller.accessoControl.util.EncryptorUtil;
import it.unisa.greenbottle.controller.accessoControl.util.SessionAdmin;
import it.unisa.greenbottle.storage.accessoStorage.dao.AdminDao;
import it.unisa.greenbottle.storage.accessoStorage.entity.Admin;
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
class LoginAdminControllerTest {

  @Mock
  private AdminDao adminDao;

  @Mock
  private SessionAdmin sessionAdmin;

  @Mock
  private BindingResult bindingResult;

  @InjectMocks
  private LoginAdminController controller;

  @Test
  void getRestituisceLaPaginaDiLoginAdmin() {
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(new LoginForm("admin@example.com", "Password1!"), model);

    assertEquals("/AccessoView/LoginAdmin", view);
    assertEquals("/loginAdmin", model.getAttribute("nameLogin"));
  }

  @Test
  void credenzialiValideApronoLaSessioneAdmin() {
    String password = "Password1!";
    Admin admin = new Admin();
    admin.setEmail("admin@example.com");
    admin.setPassword(EncryptorUtil.encrypt(password));
    when(adminDao.findAdminByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
    MockHttpSession session = new MockHttpSession();

    String view = controller.post(new LoginForm(admin.getEmail(), password), bindingResult,
        new ExtendedModelMap(), session);

    assertEquals("redirect:/admin", view);
    assertSame(sessionAdmin, session.getAttribute("admin"));
    verify(sessionAdmin).setAdmin(admin);
  }

  @Test
  void emailNonPresenteNonAutentica() {
    when(adminDao.findAdminByEmail("missing@example.com")).thenReturn(Optional.empty());
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.post(new LoginForm("missing@example.com", "Password1!"),
        bindingResult, model, new MockHttpSession());

    assertEquals("/AccessoView/LoginAdmin", view);
    assertEquals(false, model.getAttribute("existsEmail"));
    verify(sessionAdmin, never()).setAdmin(any());
  }

  @Test
  void passwordErrataNonAutentica() {
    Admin admin = new Admin();
    admin.setEmail("admin@example.com");
    admin.setPassword(EncryptorUtil.encrypt("Password1!"));
    when(adminDao.findAdminByEmail(admin.getEmail())).thenReturn(Optional.of(admin));
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.post(new LoginForm(admin.getEmail(), "WrongPass1!"), bindingResult,
        model, new MockHttpSession());

    assertEquals("/AccessoView/LoginAdmin", view);
    assertEquals(false, model.getAttribute("correctPassword"));
    verify(sessionAdmin, never()).setAdmin(any());
  }

  @Test
  void datiNonValidiNonInterroganoIlDao() {
    when(bindingResult.hasErrors()).thenReturn(true);

    String view = controller.post(new LoginForm("non-valida", "corta"), bindingResult,
        new ExtendedModelMap(), new MockHttpSession());

    assertEquals("/AccessoView/LoginAdmin", view);
    verify(adminDao, never()).findAdminByEmail(any());
  }
}
