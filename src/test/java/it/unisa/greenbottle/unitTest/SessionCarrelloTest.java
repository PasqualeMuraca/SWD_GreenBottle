package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.ordineControl.util.SessionCarrello;
import it.unisa.greenbottle.storage.catalogoStorage.dao.ProdottoDao;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Categoria;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Prodotto;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Testa la logica del carrello in sessione con ProdottoDao mockato.
 */
@ExtendWith(MockitoExtension.class)
public class SessionCarrelloTest {

  @Mock
  private ProdottoDao prodottoDao;

  @InjectMocks
  private SessionCarrello sessionCarrello;

  private Prodotto creaProdotto() {
    return new Prodotto("Acqua minerale", "Acqua naturale", null, 0.5f, 10,
        new Categoria("Bevande"));
  }

  @Test
  public void aggiuntaProdottoValidoIncrementaQuantita() {
    assertTrue(sessionCarrello.addToCarrello(1L, 2));

    assertEquals(2, sessionCarrello.getCarrello().get(1L));
  }

  @Test
  public void aggiuntaStessoProdottoSommaQuantita() {
    sessionCarrello.addToCarrello(1L, 2);
    sessionCarrello.addToCarrello(1L, 3);

    assertEquals(5, sessionCarrello.getCarrello().get(1L));
  }

  @Test
  public void aggiuntaConInputNonValidoRestituisceFalse() {
    assertFalse(sessionCarrello.addToCarrello(null, 2));
    assertFalse(sessionCarrello.addToCarrello(1L, null));
    assertFalse(sessionCarrello.addToCarrello(1L, 0));
    assertFalse(sessionCarrello.addToCarrello(1L, -3));

    assertTrue(sessionCarrello.getCarrello().isEmpty());
  }

  @Test
  public void rimozioneProdottoPresenteRestituisceTrue() {
    sessionCarrello.addToCarrello(1L, 2);

    assertTrue(sessionCarrello.removeFromCarrello(1L));
    assertFalse(sessionCarrello.getCarrello().containsKey(1L));
  }

  @Test
  public void rimozioneProdottoAssenteNullRestituisceFalse() {
    assertFalse(sessionCarrello.removeFromCarrello(99L));
    assertFalse(sessionCarrello.removeFromCarrello(null));
  }

  @Test
  public void svuotaCarrelloPienoRestituisceTrue() {
    sessionCarrello.addToCarrello(1L, 2);

    assertTrue(sessionCarrello.clearCarrello());
    assertTrue(sessionCarrello.getCarrello().isEmpty());
  }

  @Test
  public void svuotaCarrelloVuotoRestituisceFalse() {
    assertFalse(sessionCarrello.clearCarrello());
  }

  @Test
  public void carrelloRealeFiltraProdottiNonPresenti() {
    Prodotto prodotto = creaProdotto();
    sessionCarrello.addToCarrello(1L, 2);
    sessionCarrello.addToCarrello(2L, 5);
    when(prodottoDao.findById(1L)).thenReturn(Optional.of(prodotto));
    when(prodottoDao.findById(2L)).thenReturn(Optional.empty());

    Map<Prodotto, Integer> carrelloReale = sessionCarrello.getRealCarrello();

    assertEquals(1, carrelloReale.size());
    assertEquals(2, carrelloReale.get(prodotto));
    verify(prodottoDao).findById(1L);
    verify(prodottoDao).findById(2L);
  }

  @Test
  public void carrelloRealeVuotoSeCarrelloVuoto() {
    Map<Prodotto, Integer> carrelloReale = sessionCarrello.getRealCarrello();

    assertTrue(carrelloReale.isEmpty());
    assertTrue(carrelloReale instanceof HashMap);
    verifyNoInteractions(prodottoDao);
  }
}
