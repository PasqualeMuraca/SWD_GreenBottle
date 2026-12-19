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

  private Ordine ordineConData(String data) {
    Ordine ordine = new Ordine();
    ordine.setData(Timestamp.valueOf(data));
    return ordine;
  }
}
