package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.accessoControl.RegistrazioneController;
import it.unisa.greenbottle.controller.accessoControl.form.RegistrazioneForm;
import it.unisa.greenbottle.controller.accessoControl.util.EncryptorUtil;
import it.unisa.greenbottle.storage.accessoStorage.dao.ClienteDao;
import it.unisa.greenbottle.storage.accessoStorage.entity.Cliente;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

@ExtendWith(MockitoExtension.class)
class RegistrazioneControllerTest {

  @Mock
  private ClienteDao clienteDao;

  @Mock
  private BindingResult bindingResult;

  @InjectMocks
  private RegistrazioneController controller;

  @Test
  void getRestituisceLaPaginaDiRegistrazione() {
    String view = controller.get(new RegistrazioneForm());

    assertEquals("/AccessoView/Registrazione", view);
  }

  @Test
  void formNonValidoRestituisceErrore() throws Exception {
    when(bindingResult.hasErrors()).thenReturn(true);
    when(bindingResult.getFieldErrors())
        .thenReturn(List.of(new FieldError("registrazioneForm", "nome", "Nome vuoto.")));
    MockHttpServletResponse response = new MockHttpServletResponse();
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.post(new RegistrazioneForm(), bindingResult, model, response);

    assertEquals("error", view);
    assertEquals(400, response.getStatus());
    assertEquals("Nome vuoto.", model.getAttribute("message"));
    verify(clienteDao, never()).save(any(Cliente.class));
  }

  @Test
  void nuovaEmailSalvaClienteConPasswordCifrata() throws Exception {
    RegistrazioneForm form =
        new RegistrazioneForm("Mario", "Rossi", "mario@example.com", "Password1!");
    when(clienteDao.findClienteByEmail(form.getEmail())).thenReturn(Optional.empty());
    MockHttpServletResponse response = new MockHttpServletResponse();

    String view = controller.post(form, bindingResult, new ExtendedModelMap(), response);

    ArgumentCaptor<Cliente> clienteCaptor = ArgumentCaptor.forClass(Cliente.class);
    verify(clienteDao).save(clienteCaptor.capture());
    Cliente savedCliente = clienteCaptor.getValue();
    assertEquals("redirect:/login", view);
    assertEquals(200, response.getStatus());
    assertEquals(form.getEmail(), savedCliente.getEmail());
    assertNotEquals(form.getPassword(), savedCliente.getPassword());
    assertEquals(form.getPassword(), EncryptorUtil.decrypt(savedCliente.getPassword()));
  }

  @Test
  void emailGiaRegistrataNonSalvaUnAltroCliente() throws Exception {
    RegistrazioneForm form =
        new RegistrazioneForm("Mario", "Rossi", "mario@example.com", "Password1!");
    Cliente existingCliente = new Cliente();
    when(clienteDao.findClienteByEmail(form.getEmail())).thenReturn(Optional.of(existingCliente));
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.post(form, bindingResult, model, new MockHttpServletResponse());

    assertEquals("/AccessoView/Registrazione", view);
    assertEquals("Email gia' registrata.", model.getAttribute("errore"));
    assertSame(existingCliente, clienteDao.findClienteByEmail(form.getEmail()).orElseThrow());
    verify(clienteDao, never()).save(any(Cliente.class));
  }
}
