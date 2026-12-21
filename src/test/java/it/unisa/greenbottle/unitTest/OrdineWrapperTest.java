package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.greenbottle.controller.ordineControl.util.OrdineWrapper;
import it.unisa.greenbottle.storage.accessoStorage.entity.Admin;
import it.unisa.greenbottle.storage.accessoStorage.entity.Cliente;
import it.unisa.greenbottle.storage.areaPersonaleStorage.entity.Indirizzo;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Categoria;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Prodotto;
import it.unisa.greenbottle.storage.ordineStorage.entity.Composizione;
import it.unisa.greenbottle.storage.ordineStorage.entity.Ordine;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Testa tutti i metodi di lettura di OrdineWrapper.
 */
class OrdineWrapperTest {

  @Test
  void esponeTuttiDatiOrdine() {
    Cliente cliente = new Cliente();
    cliente.setId(1L);
    cliente.setNome("Mario");
    cliente.setCognome("Rossi");
    cliente.setEmail("mario.rossi@example.com");
    Admin admin = new Admin();
    admin.setId(9L);
    Indirizzo indirizzo = new Indirizzo("Via Roma", 10, "Salerno", "SA", "84100", cliente);
    Timestamp data = Timestamp.valueOf("2026-02-15 12:30:00");
    Ordine ordine = new Ordine(12.5f, Ordine.StatoSpedizione.SPEDITO, true, "carta",
        true, "Ordine di prova", data, cliente, admin);
    ordine.setId(7L);
    ordine.setIndirizzo(indirizzo);
    Prodotto prodotto = new Prodotto("Acqua", "Naturale", null, 1.5f, 10,
        new Categoria("Bevande"));
    Composizione composizione = new Composizione(prodotto, 2, ordine);
    OrdineWrapper wrapper = new OrdineWrapper(ordine, List.of(composizione));

    assertEquals(7L, wrapper.getId());
    assertEquals("Ordine di prova", wrapper.getDescrizione());
    assertEquals(12.5f, wrapper.getPrezzo(), 0.001f);
    assertEquals(Ordine.StatoSpedizione.SPEDITO, wrapper.getStato());
    assertTrue(wrapper.isRitiro());
    assertTrue(wrapper.isSupporto());
    assertEquals("Mario", wrapper.getNomeCliente());
    assertEquals("Rossi", wrapper.getCognomeCliente());
    assertEquals("mario.rossi@example.com", wrapper.getEmailCliente());
    assertEquals(data, wrapper.getData());
    assertSame(admin, wrapper.getAdmin());
    assertEquals("Via Roma 10 84100 Salerno SA", wrapper.getIndirizzo());
    Map<Prodotto, Integer> prodotti = wrapper.getProdottiOrdine();
    assertEquals(1, prodotti.size());
    assertEquals(2, prodotti.get(prodotto));
    String descrizione = wrapper.toString();
    assertTrue(descrizione.contains("id=7"));
    assertTrue(descrizione.contains("Ordine di prova"));
    assertTrue(descrizione.contains("Mario"));
  }

  @Test
  void gestisceFlagFalsiDellOrdine() {
    Ordine ordine = new Ordine(0f, Ordine.StatoSpedizione.ELABORAZIONE, false, "carta",
        false, "Descrizione", Timestamp.valueOf("2026-02-15 12:30:00"), new Cliente(), null);
    OrdineWrapper wrapper = new OrdineWrapper(ordine, List.of());

    assertFalse(wrapper.isRitiro());
    assertFalse(wrapper.isSupporto());
    assertTrue(wrapper.getProdottiOrdine().isEmpty());
  }
}
