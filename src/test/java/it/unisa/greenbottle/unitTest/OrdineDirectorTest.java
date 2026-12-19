package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.greenbottle.storage.accessoStorage.entity.Cliente;
import it.unisa.greenbottle.storage.areaPersonaleStorage.entity.Indirizzo;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Categoria;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Prodotto;
import it.unisa.greenbottle.storage.ordineStorage.entity.Composizione;
import it.unisa.greenbottle.storage.ordineStorage.entity.Ordine;
import it.unisa.greenbottle.storage.ordineStorage.entity.OrdineDirector;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Testa la creazione di ordini tramite OrdineDirector.
 */
public class OrdineDirectorTest {

  private final Cliente cliente = new Cliente();
  private final Indirizzo indirizzo = new Indirizzo();

  private Set<Composizione> creaComposizioni() {
    Prodotto prodotto =
        new Prodotto("Acqua minerale", "Acqua naturale", null, 1.5f, 10, new Categoria("Bevande"));
    Set<Composizione> composizioni = new HashSet<>();
    composizioni.add(new Composizione(prodotto, 2));
    return composizioni;
  }

  @Test
  public void ordineVuotoHaValoriDiDefault() {
    Ordine ordine = OrdineDirector.createEmptyOrdine(indirizzo, cliente);

    assertEquals(0.0f, ordine.getPrezzo(), 0.001f);
    assertEquals(Ordine.StatoSpedizione.ELABORAZIONE, ordine.getStato());
    assertFalse(ordine.isRitiro());
    assertEquals("0000-0000-0000-0000", ordine.getCarta());
    assertFalse(ordine.isSupporto());
    assertEquals("Default description", ordine.getDescrizione());
    assertNotNull(ordine.getData());
    assertSame(indirizzo, ordine.getIndirizzo());
    assertSame(cliente, ordine.getCliente());
    assertNull(ordine.getAdmin());
    assertTrue(ordine.getComposizioni().isEmpty());
  }

  @Test
  public void ordineConSupportoCollegaLeComposizioni() {
    Set<Composizione> composizioni = creaComposizioni();

    Ordine ordine = OrdineDirector.createOrdineConSupporto(3.0f, false, "1234-5678-9012-3456",
        "Consegna al primo piano", indirizzo, cliente, composizioni);

    assertEquals(3.0f, ordine.getPrezzo(), 0.001f);
    assertEquals(Ordine.StatoSpedizione.ELABORAZIONE, ordine.getStato());
    assertFalse(ordine.isRitiro());
    assertEquals("1234-5678-9012-3456", ordine.getCarta());
    assertTrue(ordine.isSupporto());
    assertEquals("Consegna al primo piano", ordine.getDescrizione());
    assertNotNull(ordine.getData());
    assertSame(indirizzo, ordine.getIndirizzo());
    assertSame(cliente, ordine.getCliente());
    assertNull(ordine.getAdmin());
    assertSame(composizioni, ordine.getComposizioni());
    for (Composizione composizione : composizioni) {
      assertSame(ordine, composizione.getOrdine());
    }
  }

  @Test
  public void ordineSenzaSupportoCollegaLeComposizioni() {
    Set<Composizione> composizioni = creaComposizioni();

    Ordine ordine = OrdineDirector.createOrdine(3.0f, true, "0000-0000-0000-0000", indirizzo,
        cliente, composizioni);

    assertEquals(3.0f, ordine.getPrezzo(), 0.001f);
    assertEquals(Ordine.StatoSpedizione.ELABORAZIONE, ordine.getStato());
    assertTrue(ordine.isRitiro());
    assertFalse(ordine.isSupporto());
    assertNull(ordine.getDescrizione());
    assertSame(composizioni, ordine.getComposizioni());
    for (Composizione composizione : composizioni) {
      assertSame(ordine, composizione.getOrdine());
    }
  }
}
