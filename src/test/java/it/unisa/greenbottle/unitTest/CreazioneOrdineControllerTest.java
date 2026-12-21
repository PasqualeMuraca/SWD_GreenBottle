package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.accessoControl.util.SessionCliente;
import it.unisa.greenbottle.controller.ordineControl.CreazioneOrdineController;
import it.unisa.greenbottle.controller.ordineControl.form.OrdineForm;
import it.unisa.greenbottle.controller.ordineControl.util.SessionCarrello;
import it.unisa.greenbottle.storage.accessoStorage.entity.Cliente;
import it.unisa.greenbottle.storage.areaPersonaleStorage.dao.IndirizzoDao;
import it.unisa.greenbottle.storage.areaPersonaleStorage.entity.Indirizzo;
import it.unisa.greenbottle.storage.catalogoStorage.dao.ProdottoDao;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Categoria;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Prodotto;
import it.unisa.greenbottle.storage.ordineStorage.dao.OrdineDao;
import it.unisa.greenbottle.storage.ordineStorage.entity.Ordine;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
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

@ExtendWith(MockitoExtension.class)
class CreazioneOrdineControllerTest {

  @Mock
  private OrdineDao ordineDao;

  @Mock
  private ProdottoDao prodottoDao;

  @Mock
  private IndirizzoDao indirizzoDao;

  @Mock
  private SessionCliente sessionCliente;

  @Mock
  private SessionCarrello sessionCarrello;

  @Mock
  private BindingResult bindingResult;

  @InjectMocks
  private CreazioneOrdineController controller;

  @Test
  void getConClienteNonAutenticatoReindirizzaAlLogin() throws Exception {
    when(sessionCliente.getCliente()).thenReturn(Optional.empty());

    String view = controller.get(new ExtendedModelMap(), new MockHttpServletResponse());

    assertEquals("redirect:/login", view);
  }

  @Test
  void getConCarrelloVuotoRestituisceBadRequest() throws Exception {
    when(sessionCliente.getCliente()).thenReturn(Optional.of(new Cliente()));
    when(sessionCarrello.getRealCarrello()).thenReturn(Map.of());
    MockHttpServletResponse response = new MockHttpServletResponse();

    String view = controller.get(new ExtendedModelMap(), response);

    assertEquals("redirect:/", view);
    assertEquals(HttpServletResponse.SC_BAD_REQUEST, response.getStatus());
  }

  @Test
  void getConCarrelloPienoMostraCheckout() throws Exception {
    Cliente cliente = new Cliente();
    Prodotto prodotto = new Prodotto("Acqua", "Naturale", null, 2.5f, 10,
        new Categoria("Bevande"));
    Map<Prodotto, Integer> carrello = Map.of(prodotto, 2);
    when(sessionCliente.getCliente()).thenReturn(Optional.of(cliente));
    when(sessionCarrello.getRealCarrello()).thenReturn(carrello);
    when(indirizzoDao.findAllByCliente(cliente)).thenReturn(Optional.empty());
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(model, new MockHttpServletResponse());

    assertEquals("OrdineView/Checkout", view);
    assertEquals(carrello, model.getAttribute("carrello"));
  }

  @Test
  void postConClienteNonAutenticatoReindirizzaAlLogin() throws Exception {
    when(sessionCliente.getCliente()).thenReturn(Optional.empty());

    String view = controller.post(formOrdine(4L), bindingResult, new ExtendedModelMap(),
        new MockHttpServletResponse());

    assertEquals("redirect:/login", view);
    verifyNoInteractions(ordineDao);
  }

  @Test
  void carrelloValidoCreaOrdineCollegatoPoiPulisceCarrello() throws Exception {
    Cliente cliente = new Cliente();
    Indirizzo indirizzo = new Indirizzo();
    Prodotto prodotto = new Prodotto("Acqua", "Naturale", null, 2.5f, 10,
        new Categoria("Bevande"));
    when(sessionCliente.getCliente()).thenReturn(Optional.of(cliente));
    when(sessionCarrello.getCarrello()).thenReturn(Map.of(1L, 3));
    when(prodottoDao.findProdottoById(1L)).thenReturn(Optional.of(prodotto));
    when(indirizzoDao.findIndirizzoById(4L)).thenReturn(Optional.of(indirizzo));
    when(ordineDao.save(any(Ordine.class))).thenAnswer(invocation -> {
      Ordine ordine = invocation.getArgument(0);
      ordine.setId(12L);
      return ordine;
    });

    String view = controller.post(formOrdine(4L), bindingResult, new ExtendedModelMap(),
        new MockHttpServletResponse());

    ArgumentCaptor<Ordine> ordineCaptor = ArgumentCaptor.forClass(Ordine.class);
    verify(ordineDao).save(ordineCaptor.capture());
    Ordine ordineSalvato = ordineCaptor.getValue();
    assertEquals("redirect:/areaPersonale/visualizzaStatoOrdine?id=12", view);
    assertEquals(7.5f, ordineSalvato.getPrezzo(), 0.001f);
    assertEquals("Mario Rossi/12/27/3456", ordineSalvato.getCarta());
    assertSame(cliente, ordineSalvato.getCliente());
    assertSame(indirizzo, ordineSalvato.getIndirizzo());
    assertEquals(1, ordineSalvato.getComposizioni().size());
    assertEquals(3, ordineSalvato.getComposizioni().iterator().next().getQuantita());
    verify(sessionCarrello).clearCarrello();
  }

  @Test
  void prodottoRimossoDalCatalogoImpedisceOrdineParziale() throws Exception {
    when(sessionCliente.getCliente()).thenReturn(Optional.of(new Cliente()));
    when(sessionCarrello.getCarrello()).thenReturn(Map.of(99L, 1));
    when(prodottoDao.findProdottoById(99L)).thenReturn(Optional.empty());
    MockHttpServletResponse response = new MockHttpServletResponse();

    String view = controller.post(formOrdine(4L), bindingResult, new ExtendedModelMap(), response);

    assertEquals("redirect:/", view);
    assertEquals(HttpServletResponse.SC_BAD_REQUEST, response.getStatus());
    verify(ordineDao, never()).save(any(Ordine.class));
    verify(sessionCarrello, never()).clearCarrello();
  }

  @Test
  void postConCarrelloVuotoRestituisceFallback() throws Exception {
    when(sessionCliente.getCliente()).thenReturn(Optional.of(new Cliente()));
    when(sessionCarrello.getCarrello()).thenReturn(Map.of());
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.post(formOrdine(4L), bindingResult, model,
        new MockHttpServletResponse());

    assertEquals("redirect:/", view);
    assertEquals("Il carrello è vuoto", model.getAttribute("errore"));
    verifyNoInteractions(prodottoDao);
    verifyNoInteractions(ordineDao);
  }

  @Test
  void quantitaUgualeAllaDisponibilitaCreaOrdine() throws Exception {
    Cliente cliente = new Cliente();
    Indirizzo indirizzo = new Indirizzo();
    Prodotto prodotto = new Prodotto("Acqua", "Naturale", null, 2.5f, 3,
        new Categoria("Bevande"));
    when(sessionCliente.getCliente()).thenReturn(Optional.of(cliente));
    when(sessionCarrello.getCarrello()).thenReturn(Map.of(1L, 3));
    when(prodottoDao.findProdottoById(1L)).thenReturn(Optional.of(prodotto));
    when(indirizzoDao.findIndirizzoById(4L)).thenReturn(Optional.of(indirizzo));
    when(ordineDao.save(any(Ordine.class))).thenAnswer(invocation -> {
      Ordine ordine = invocation.getArgument(0);
      ordine.setId(20L);
      return ordine;
    });

    String view = controller.post(formOrdine(4L), bindingResult, new ExtendedModelMap(),
        new MockHttpServletResponse());

    assertEquals("redirect:/areaPersonale/visualizzaStatoOrdine?id=20", view);
    verify(ordineDao).save(any(Ordine.class));
    verify(sessionCarrello).clearCarrello();
  }

  @Test
  void ordineConSupportoSalvaOrdineDiSupporto() throws Exception {
    Cliente cliente = new Cliente();
    Indirizzo indirizzo = new Indirizzo();
    Prodotto prodotto = new Prodotto("Acqua", "Naturale", null, 2.5f, 5,
        new Categoria("Bevande"));
    when(sessionCliente.getCliente()).thenReturn(Optional.of(cliente));
    when(sessionCarrello.getCarrello()).thenReturn(Map.of(1L, 1));
    when(prodottoDao.findProdottoById(1L)).thenReturn(Optional.of(prodotto));
    when(indirizzoDao.findIndirizzoById(4L)).thenReturn(Optional.of(indirizzo));
    when(ordineDao.save(any(Ordine.class))).thenAnswer(invocation -> {
      Ordine ordine = invocation.getArgument(0);
      ordine.setId(20L);
      return ordine;
    });
    OrdineForm form = new OrdineForm("1234-5678-9012-3456", "12/27", "123", "Mario Rossi",
        4L, true, false, "Supporto");

    final String view = controller.post(form, bindingResult, new ExtendedModelMap(),
        new MockHttpServletResponse());

    ArgumentCaptor<Ordine> captor = ArgumentCaptor.forClass(Ordine.class);
    verify(ordineDao).save(captor.capture());
    assertTrue(captor.getValue().isSupporto());
    assertFalse(captor.getValue().isRitiro());
    assertEquals("Supporto", captor.getValue().getDescrizione());
    assertEquals("redirect:/areaPersonale/visualizzaStatoOrdine?id=20", view);
  }

  @Test
  void quantitaInsufficienteNonCreaNeSvuotaCarrello() throws Exception {
    Prodotto prodotto = new Prodotto("Acqua", "Naturale", null, 2.5f, 2,
        new Categoria("Bevande"));
    when(sessionCliente.getCliente()).thenReturn(Optional.of(new Cliente()));
    when(sessionCarrello.getCarrello()).thenReturn(Map.of(1L, 3));
    when(prodottoDao.findProdottoById(1L)).thenReturn(Optional.of(prodotto));
    MockHttpServletResponse response = new MockHttpServletResponse();

    String view = controller.post(formOrdine(4L), bindingResult, new ExtendedModelMap(),
        response);

    assertEquals("redirect:/", view);
    assertTrue(response.getErrorMessage().contains("non disponibile in quantità richiesta"));
    assertEquals(HttpServletResponse.SC_BAD_REQUEST, response.getStatus());
    verify(ordineDao, never()).save(any(Ordine.class));
    verify(sessionCarrello, never()).clearCarrello();
  }

  private OrdineForm formOrdine(Long indirizzo) {
    return new OrdineForm("1234-5678-9012-3456", "12/27", "123", "Mario Rossi", indirizzo, false,
        false, "");
  }
}
