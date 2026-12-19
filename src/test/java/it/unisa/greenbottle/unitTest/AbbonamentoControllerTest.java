package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.abbonamentoControl.AbbonamentoController;
import it.unisa.greenbottle.controller.abbonamentoControl.form.AbbonamentoForm;
import it.unisa.greenbottle.controller.accessoControl.util.SessionCliente;
import it.unisa.greenbottle.storage.abbonamentoStorage.dao.AbbonamentoDao;
import it.unisa.greenbottle.storage.abbonamentoStorage.dao.DisposizioneDao;
import it.unisa.greenbottle.storage.abbonamentoStorage.entity.Abbonamento;
import it.unisa.greenbottle.storage.accessoStorage.dao.ClienteDao;
import it.unisa.greenbottle.storage.accessoStorage.entity.Cliente;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

@ExtendWith(MockitoExtension.class)
class AbbonamentoControllerTest {

  @Mock
  private AbbonamentoDao abbonamentoDao;

  @Mock
  private SessionCliente sessionCliente;

  @Mock
  private DisposizioneDao disposizioneDao;

  @Mock
  private ClienteDao clienteDao;

  @Mock
  private BindingResult bindingResult;

  @InjectMocks
  private AbbonamentoController controller;

  @Test
  void getConTipoValidoCaricaGliAbbonamenti() {
    Abbonamento abbonamento = new Abbonamento();
    abbonamento.setId(1L);
    when(abbonamentoDao.findAbbonamentoByTipo(Abbonamento.TipoAbbonamento.BRONZE))
        .thenReturn(List.of(abbonamento));
    when(disposizioneDao.findDisposizioneByAbbonamento(abbonamento)).thenReturn(List.of());
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get("BRONZE", null, model);

    assertEquals("AbbonamentoView/Abbonamenti", view);
    List<?> abbonamenti = (List<?>) model.getAttribute("abbonamenti");
    assertNotNull(abbonamenti);
    assertEquals(1, abbonamenti.size());
  }

  @Test
  void getConIdMostraCheckoutAbbonamento() {
    Abbonamento abbonamento = new Abbonamento();
    abbonamento.setId(5L);
    when(abbonamentoDao.findAbbonamentoById(5L)).thenReturn(Optional.of(abbonamento));
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(null, 5L, model);

    assertEquals("AbbonamentoView/CheckoutAbbonamento", view);
    assertSame(abbonamento, model.getAttribute("abbonamento"));
  }

  @Test
  void getSenzaParametriRestituisceListaVuota() {
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(null, null, model);

    assertEquals("AbbonamentoView/Abbonamenti", view);
    assertEquals(List.of(), model.getAttribute("abbonamenti"));
    verifyNoInteractions(abbonamentoDao, disposizioneDao);
  }

  @Test
  void getConTipoNonValidoLanciaEccezione() {
    assertThrows(IllegalArgumentException.class,
        () -> controller.get("PLATINUM", null, new ExtendedModelMap()));
    verifyNoInteractions(abbonamentoDao);
  }

  @Test
  void clienteAutenticatoSottoscriveAbbonamento() throws Exception {
    Cliente cliente = new Cliente();
    Abbonamento abbonamento = new Abbonamento();
    abbonamento.setId(7L);
    when(sessionCliente.getCliente()).thenReturn(Optional.of(cliente));
    when(abbonamentoDao.findAbbonamentoById(7L)).thenReturn(Optional.of(abbonamento));
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.post(
        new AbbonamentoForm(7L, "1234-5678-9012-3456", "12/27", "123", "Mario Rossi"),
        bindingResult, model, new MockHttpServletResponse());

    assertEquals("redirect:/areaPersonale", view);
    assertSame(abbonamento, cliente.getAbbonamento());
    assertNotNull(cliente.getSottoscrizione());
    assertEquals(7L, model.getAttribute("abbonamento"));
    verify(clienteDao).save(cliente);
  }

  @Test
  void clienteNonAutenticatoNonSottoscrive() throws Exception {
    when(sessionCliente.getCliente()).thenReturn(Optional.empty());
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.post(
        new AbbonamentoForm(7L, "1234-5678-9012-3456", "12/27", "123", "Mario Rossi"),
        bindingResult, model, new MockHttpServletResponse());

    assertEquals("redirect:/login", view);
    assertEquals("Non loggato.", model.getAttribute("errore"));
    verifyNoInteractions(abbonamentoDao, clienteDao);
  }

  @Test
  void abbonamentoNonTrovatoRestituisceNotFound() throws Exception {
    when(sessionCliente.getCliente()).thenReturn(Optional.of(new Cliente()));
    when(abbonamentoDao.findAbbonamentoById(99L)).thenReturn(Optional.empty());
    MockHttpServletResponse response = new MockHttpServletResponse();

    String view = controller.post(
        new AbbonamentoForm(99L, "1234-5678-9012-3456", "12/27", "123", "Mario Rossi"),
        bindingResult, new ExtendedModelMap(), response);

    assertEquals("error", view);
    assertEquals(404, response.getStatus());
    verify(clienteDao, never()).save(any());
  }

  @Test
  void formNonValidoRestituisceErrore() throws Exception {
    when(bindingResult.hasErrors()).thenReturn(true);
    when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("abbonamentoForm",
        "nomeTitolare", "Nome del titolare della carta non valido.")));
    MockHttpServletResponse response = new MockHttpServletResponse();
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.post(
        new AbbonamentoForm(7L, "1234-5678-9012-3456", "12/27", "123", "C32"),
        bindingResult, model, response);

    assertEquals("error", view);
    assertEquals(400, response.getStatus());
    assertEquals("Nome del titolare della carta non valido.", model.getAttribute("message"));
    verifyNoInteractions(clienteDao);
  }
}
