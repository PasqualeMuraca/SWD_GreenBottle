package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.accessoControl.util.SessionAdmin;
import it.unisa.greenbottle.controller.ordineControl.VisualizzaOrdiniAdminController;
import it.unisa.greenbottle.controller.ordineControl.util.OrdineWrapper;
import it.unisa.greenbottle.storage.ordineStorage.dao.ComposizioneDao;
import it.unisa.greenbottle.storage.ordineStorage.dao.OrdineDao;
import it.unisa.greenbottle.storage.ordineStorage.entity.Ordine;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;

/**
 * Testa la visualizzazione degli ordini da parte dell'admin.
 */
@ExtendWith(MockitoExtension.class)
class VisualizzaOrdiniAdminControllerTest {

  @Mock
  private OrdineDao ordineDao;

  @Mock
  private ComposizioneDao composizioneDao;

  @Mock
  private SessionAdmin sessionAdmin;

  @InjectMocks
  private VisualizzaOrdiniAdminController controller;

  @Test
  @SuppressWarnings("unchecked")
  void ordiniInElaborazioneVengonoMostrati() {
    Ordine ordine = new Ordine();
    ordine.setId(1L);
    when(ordineDao.findOrdineByStato(Ordine.StatoSpedizione.ELABORAZIONE))
        .thenReturn(List.of(ordine));
    when(composizioneDao.findComposizioneByOrdine(ordine)).thenReturn(List.of());
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(model);

    assertEquals("/OrdineView/VisualizzaOrdiniAdmin", view);
    List<OrdineWrapper> ordini = (List<OrdineWrapper>) model.getAttribute("ordini");
    assertNotNull(ordini);
    assertEquals(1, ordini.size());
    assertEquals(Ordine.StatoSpedizione.class, model.getAttribute("StatoSpedizione"));
    verify(composizioneDao).findComposizioneByOrdine(ordine);
  }
}
