package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.accessoControl.util.SessionCliente;
import it.unisa.greenbottle.controller.areaPersonaleControl.VisualizzaStoricoOrdiniController;
import it.unisa.greenbottle.controller.areaPersonaleControl.form.DataForm;
import it.unisa.greenbottle.storage.accessoStorage.entity.Cliente;
import it.unisa.greenbottle.storage.ordineStorage.dao.OrdineDao;
import it.unisa.greenbottle.storage.ordineStorage.entity.Ordine;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

@ExtendWith(MockitoExtension.class)
class VisualizzaStoricoOrdiniControllerTest {

  @Mock
  private OrdineDao ordineDao;

  @Mock
  private SessionCliente sessionCliente;

  @Mock
  private BindingResult bindingResult;

  @InjectMocks
  private VisualizzaStoricoOrdiniController controller;

  @Test
  void clienteNonAutenticatoReindirizzaAlLogin() throws Exception {
    when(sessionCliente.getCliente()).thenReturn(Optional.empty());

    String view = controller.get(new DataForm("2026-02-01", "2026-02-28"), bindingResult,
        new ExtendedModelMap(), new MockHttpServletResponse(), new MockHttpServletRequest());

    assertEquals("redirect:/login", view);
    verifyNoInteractions(ordineDao);
  }

  @Test
  void mostraSoloOrdiniNelPeriodoRichiesto() throws Exception {
    Cliente cliente = new Cliente();
    Ordine incluso = ordineConData("2026-02-15 12:00:00");
    Ordine escluso = ordineConData("2026-03-01 12:00:00");
    when(sessionCliente.getCliente()).thenReturn(Optional.of(cliente));
    when(ordineDao.findOrdineByCliente(cliente)).thenReturn(List.of(incluso, escluso));
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(new DataForm("2026-02-01", "2026-02-28"), bindingResult, model,
        new MockHttpServletResponse(), new MockHttpServletRequest());

    assertEquals("/AreaPersonaleView/StoricoOrdini", view);
    assertEquals(1, ((List<?>) model.getAttribute("ordini")).size());
    verify(ordineDao).findOrdineByCliente(cliente);
  }

  @Test
  void intervalloInvertitoNonInterrogaGliOrdini() throws Exception {
    when(sessionCliente.getCliente()).thenReturn(Optional.of(new Cliente()));
    MockHttpServletResponse response = new MockHttpServletResponse();

    controller.get(new DataForm("2026-03-01", "2026-02-01"), bindingResult,
        new ExtendedModelMap(), response, new MockHttpServletRequest());

    assertEquals(400, response.getStatus());
    verify(ordineDao, never()).findOrdineByCliente(org.mockito.ArgumentMatchers.any());
  }

  @Test
  void erroreDiValidazioneRestituisceBadRequest() throws Exception {
    when(bindingResult.hasErrors()).thenReturn(true);
    when(bindingResult.getFieldErrors()).thenReturn(
        List.of(new FieldError("dataForm", "startDate", "Data di inizio non valida.")));
    ExtendedModelMap model = new ExtendedModelMap();
    MockHttpServletResponse response = new MockHttpServletResponse();

    String view = controller.get(new DataForm("2026-02-01", "2026-02-28"), bindingResult,
        model, response, new MockHttpServletRequest());

    assertEquals("error", view);
    assertEquals(400, response.getStatus());
    assertEquals("Data di inizio non valida.", model.getAttribute("message"));
    verifyNoInteractions(ordineDao);
  }

  @Test
  void dataInizioNonValidaRestituisceBadRequest() throws Exception {
    when(sessionCliente.getCliente()).thenReturn(Optional.of(new Cliente()));
    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpServletResponse response = new MockHttpServletResponse();
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(new DataForm("non-data", "2026-02-28"), bindingResult,
        model, response, request);

    assertEquals("/AreaPersonaleView/StoricoOrdini", view);
    assertEquals(400, response.getStatus());
    assertEquals("Data di inizio non valida.", request.getAttribute("message"));
    assertEquals(400, request.getAttribute("status"));
    verifyNoInteractions(ordineDao);
  }

  @Test
  void dataFineNonValidaRestituisceBadRequest() throws Exception {
    when(sessionCliente.getCliente()).thenReturn(Optional.of(new Cliente()));
    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpServletResponse response = new MockHttpServletResponse();
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(new DataForm("2026-02-01", "non-data"), bindingResult,
        model, response, request);

    assertEquals("/AreaPersonaleView/StoricoOrdini", view);
    assertEquals(400, response.getStatus());
    assertEquals("Data di fine non valida.", request.getAttribute("message"));
    verifyNoInteractions(ordineDao);
  }

  @Test
  void dateVuoteUsanoIntervalloPredefinito() throws Exception {
    Cliente cliente = new Cliente();
    Ordine incluso = ordineConData("2024-06-01 12:00:00");
    Ordine primaDelMinimo = ordineConData("2022-12-31 23:59:59");
    Ordine dopoLaFine = ordineConData("2999-01-01 00:00:00");
    when(sessionCliente.getCliente()).thenReturn(Optional.of(cliente));
    when(ordineDao.findOrdineByCliente(cliente))
        .thenReturn(List.of(primaDelMinimo, incluso, dopoLaFine));
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(new DataForm("", ""), bindingResult, model,
        new MockHttpServletResponse(), new MockHttpServletRequest());

    assertEquals("/AreaPersonaleView/StoricoOrdini", view);
    assertEquals(1, ((List<?>) model.getAttribute("ordini")).size());
  }

  @Test
  void intervalloIncludeGliEstremi() throws Exception {
    Cliente cliente = new Cliente();
    Ordine prima = ordineConData("2026-01-31 23:59:59");
    Ordine inizio = ordineConData("2026-02-01 00:00:00");
    Ordine centrale = ordineConData("2026-02-14 12:00:00");
    Ordine fine = ordineConData("2026-02-28 23:59:59");
    Ordine dopo = ordineConData("2026-03-01 00:00:00");
    when(sessionCliente.getCliente()).thenReturn(Optional.of(cliente));
    when(ordineDao.findOrdineByCliente(cliente))
        .thenReturn(List.of(prima, inizio, centrale, fine, dopo));
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(new DataForm("2026-02-01", "2026-02-28"), bindingResult, model,
        new MockHttpServletResponse(), new MockHttpServletRequest());

    assertEquals("/AreaPersonaleView/StoricoOrdini", view);
    assertEquals(3, ((List<?>) model.getAttribute("ordini")).size());
  }

  private Ordine ordineConData(String data) {
    Ordine ordine = new Ordine();
    ordine.setData(Timestamp.valueOf(data));
    return ordine;
  }
}
