package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.ordineControl.VisualizzaCarrelloController;
import it.unisa.greenbottle.controller.ordineControl.util.SessionCarrello;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Prodotto;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;

/**
 * Testa la visualizzazione del carrello.
 */
@ExtendWith(MockitoExtension.class)
class VisualizzaCarrelloControllerTest {

  @Mock
  private SessionCarrello sessionCarrello;

  @InjectMocks
  private VisualizzaCarrelloController controller;

  @Test
  void carrelloVieneAggiuntoAlModel() {
    Prodotto prodotto = new Prodotto();
    Map<Prodotto, Integer> carrello = Map.of(prodotto, 2);
    when(sessionCarrello.getRealCarrello()).thenReturn(carrello);
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(model);

    assertEquals("/OrdineView/Carrello", view);
    assertEquals(carrello, model.getAttribute("carrello"));
  }
}
