package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.accessoControl.util.SessionCliente;
import it.unisa.greenbottle.controller.ordineControl.VisualizzaStatoOrdineController;
import it.unisa.greenbottle.storage.accessoStorage.entity.Cliente;
import it.unisa.greenbottle.storage.ordineStorage.dao.ComposizioneDao;
import it.unisa.greenbottle.storage.ordineStorage.dao.OrdineDao;
import it.unisa.greenbottle.storage.ordineStorage.entity.Ordine;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.ui.ExtendedModelMap;

@ExtendWith(MockitoExtension.class)
class VisualizzaStatoOrdineControllerTest {

  @Mock
  private OrdineDao ordineDao;

  @Mock
  private ComposizioneDao composizioneDao;

  @Mock
  private SessionCliente sessionCliente;

  @InjectMocks
  private VisualizzaStatoOrdineController controller;

  @Test
  void clienteVisualizzaIlProprioOrdine() throws Exception {
    Cliente cliente = new Cliente();
    Ordine ordine = ordinePer(cliente);
    when(sessionCliente.getCliente()).thenReturn(Optional.of(cliente));
    when(ordineDao.findOrdineById(1L)).thenReturn(Optional.of(ordine));
    when(composizioneDao.findComposizioneByOrdine(ordine)).thenReturn(List.of());
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(1L, model, new MockHttpServletResponse());

    assertEquals("/OrdineView/VisualizzaStatoOrdine", view);
    assertNotNull(model.getAttribute("ordine"));
    verify(composizioneDao).findComposizioneByOrdine(ordine);
  }

  @Test
  void clienteNonVisualizzaOrdineAltrui() throws Exception {
    Cliente clienteAutenticato = new Cliente();
    clienteAutenticato.setId(1L);
    Cliente altroCliente = new Cliente();
    altroCliente.setId(2L);
    when(sessionCliente.getCliente()).thenReturn(Optional.of(clienteAutenticato));
    when(ordineDao.findOrdineById(1L)).thenReturn(Optional.of(ordinePer(altroCliente)));
    MockHttpServletResponse response = new MockHttpServletResponse();

    String view = controller.get(1L, new ExtendedModelMap(), response);

    assertEquals("error", view);
    assertEquals(403, response.getStatus());
    verify(composizioneDao, never()).findComposizioneByOrdine(org.mockito.ArgumentMatchers.any());
  }

  @Test
  void eliminaOrdineProprio() {
    Cliente cliente = new Cliente();
    cliente.setId(1L);
    Ordine ordine = ordinePer(cliente);
    when(sessionCliente.getCliente()).thenReturn(Optional.of(cliente));
    when(ordineDao.findOrdineById(1L)).thenReturn(Optional.of(ordine));
    when(composizioneDao.findComposizioneByOrdine(ordine)).thenReturn(List.of());

    String view = controller.post(1L);

    assertEquals("redirect:/areaPersonale/visualizzaStoricoOrdini", view);
    verify(composizioneDao).deleteAll(List.of());
    verify(ordineDao).delete(ordine);
  }

  @Test
  void eliminaOrdineAssenteRestituisceErrore() {
    when(sessionCliente.getCliente()).thenReturn(Optional.of(new Cliente()));
    when(ordineDao.findOrdineById(99L)).thenReturn(Optional.empty());

    String view = controller.post(99L);

    assertEquals("/error", view);
    verify(ordineDao, never()).delete(org.mockito.ArgumentMatchers.any());
  }

  @Test
  void eliminaOrdineAltruiRestituisceErrore() {
    Cliente cliente = new Cliente();
    cliente.setId(1L);
    Cliente altroCliente = new Cliente();
    altroCliente.setId(2L);
    Ordine ordine = ordinePer(altroCliente);
    when(sessionCliente.getCliente()).thenReturn(Optional.of(cliente));
    when(ordineDao.findOrdineById(1L)).thenReturn(Optional.of(ordine));

    String view = controller.post(1L);

    assertEquals("/error", view);
    verify(ordineDao, never()).delete(org.mockito.ArgumentMatchers.any());
    verify(composizioneDao, never()).deleteAll(org.mockito.ArgumentMatchers.anyList());
  }

  private Ordine ordinePer(Cliente cliente) {
    Ordine ordine = new Ordine();
    ordine.setId(1L);
    ordine.setCliente(cliente);
    return ordine;
  }
}
