package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.ordineControl.AggiungiAlCarrelloController;
import it.unisa.greenbottle.controller.ordineControl.form.ProdottoForm;
import it.unisa.greenbottle.controller.ordineControl.util.SessionCarrello;
import it.unisa.greenbottle.storage.catalogoStorage.dao.ProdottoDao;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Prodotto;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AggiungiAlCarrelloControllerTest {

  @Mock
  private ProdottoDao prodottoDao;

  @Mock
  private SessionCarrello sessionCarrello;

  @InjectMocks
  private AggiungiAlCarrelloController controller;

  @Test
  void prodottoDisponibileVieneAggiuntoAlCarrello() {
    Prodotto prodotto = new Prodotto();
    prodotto.setId(3L);
    prodotto.setQuantita(5);
    when(prodottoDao.findProdottoById(3L)).thenReturn(Optional.of(prodotto));

    String view = controller.post(new ProdottoForm(3L, 2));

    assertEquals("redirect:/catalogo", view);
    verify(sessionCarrello).addToCarrello(3L, 2);
  }

  @Test
  void quantitaOltreLaDisponibilitaNonVieneAggiunta() {
    Prodotto prodotto = new Prodotto();
    prodotto.setId(3L);
    prodotto.setQuantita(1);
    when(prodottoDao.findProdottoById(3L)).thenReturn(Optional.of(prodotto));

    String view = controller.post(new ProdottoForm(3L, 2));

    assertEquals("error", view);
    verify(sessionCarrello, never()).addToCarrello(3L, 2);
  }

  @Test
  void prodottoNonPresenteRestituisceErrore() {
    when(prodottoDao.findProdottoById(99L)).thenReturn(Optional.empty());

    String view = controller.post(new ProdottoForm(99L, 1));

    assertEquals("error", view);
    verifyNoInteractions(sessionCarrello);
  }
}
