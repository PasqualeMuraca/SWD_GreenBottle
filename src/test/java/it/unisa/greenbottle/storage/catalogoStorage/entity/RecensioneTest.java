package it.unisa.greenbottle.storage.catalogoStorage.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import it.unisa.greenbottle.storage.accessoStorage.entity.Cliente;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Recensione.VotoRecensione;
import org.junit.jupiter.api.Test;

/**
 * Testa Recensione e la conversione dei voti.
 */
class RecensioneTest {

  @Test
  void costruttoreImpostaCampi() {
    Cliente cliente = new Cliente();
    Prodotto prodotto = new Prodotto();
    Recensione recensione = new Recensione("Ottimo prodotto", VotoRecensione.CINQUE,
        prodotto, cliente);

    assertEquals("Ottimo prodotto", recensione.getDescrizione());
    assertEquals(VotoRecensione.CINQUE, recensione.getVoto());
    assertSame(prodotto, recensione.getProdotto());
    assertSame(cliente, recensione.getCliente());
  }

  @Test
  void fromValueConverteValoriValidi() {
    assertEquals(VotoRecensione.UNO, VotoRecensione.fromValue(1));
    assertEquals(VotoRecensione.DUE, VotoRecensione.fromValue(2));
    assertEquals(VotoRecensione.TRE, VotoRecensione.fromValue(3));
    assertEquals(VotoRecensione.QUATTRO, VotoRecensione.fromValue(4));
    assertEquals(VotoRecensione.CINQUE, VotoRecensione.fromValue(5));
  }

  @Test
  void fromValueRestituisceNullPerValoriNonValidi() {
    assertNull(VotoRecensione.fromValue(0));
    assertNull(VotoRecensione.fromValue(6));
  }
}
