package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.greenbottle.storage.catalogoStorage.entity.Categoria;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Prodotto;
import it.unisa.greenbottle.storage.ordineStorage.entity.Composizione;
import it.unisa.greenbottle.storage.ordineStorage.entity.Ordine;
import org.junit.jupiter.api.Test;

/**
 * Testa Composizione: quantità, equals e hashCode.
 */
class ComposizioneTest {

  private Prodotto creaProdotto(int quantita) {
    return new Prodotto("Acqua", "Naturale", null, 1.5f, quantita,
        new Categoria("Bevande"));
  }

  @Test
  void costruttoreConOrdineImpostaCampi() {
    Ordine ordine = new Ordine();
    Prodotto prodotto = creaProdotto(5);

    Composizione composizione = new Composizione(prodotto, 2, ordine);

    assertEquals(prodotto, composizione.getProdotto());
    assertEquals(2, composizione.getQuantita());
    assertEquals(ordine, composizione.getOrdine());
  }

  @Test
  void updateQuantitaProdottoDecrementaLaDisponibilita() {
    Prodotto prodotto = creaProdotto(5);
    Composizione composizione = new Composizione(prodotto, 2);

    composizione.updateQuantitaProdotto();

    assertEquals(3, prodotto.getQuantita());
  }

  @Test
  void updateQuantitaProdottoAccettaQuantitaUgualeAllaDisponibilita() {
    Prodotto prodotto = creaProdotto(5);
    Composizione composizione = new Composizione(prodotto, 5);

    composizione.updateQuantitaProdotto();

    assertEquals(0, prodotto.getQuantita());
  }

  @Test
  void updateQuantitaProdottoLanciaEccezioneSeInsufficiente() {
    Prodotto prodotto = creaProdotto(2);
    Composizione composizione = new Composizione(prodotto, 3);

    assertThrows(IllegalArgumentException.class, composizione::updateQuantitaProdotto);
    assertEquals(2, prodotto.getQuantita());
  }

  @Test
  void equalsConfrontaPerId() {
    Composizione composizione = new Composizione();
    composizione.setId(10L);
    Composizione stessoId = new Composizione();
    stessoId.setId(10L);
    Composizione altroId = new Composizione();
    altroId.setId(11L);

    assertTrue(composizione.equals(composizione));
    assertFalse(composizione.equals(null));
    assertFalse(composizione.equals("test"));
    assertEquals(composizione, stessoId);
    assertNotEquals(composizione, altroId);
    assertFalse(new Composizione().equals(new Composizione()));
  }

  @Test
  void hashCodeUsaIdSePresente() {
    Composizione senzaId = new Composizione();
    Composizione conId = new Composizione();
    conId.setId(42L);

    assertEquals(0, senzaId.hashCode());
    assertEquals(Long.valueOf(42L).hashCode(), conId.hashCode());
  }
}
