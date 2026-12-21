package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.greenbottle.controller.abbonamentoControl.util.AbbonamentoWrapper;
import it.unisa.greenbottle.storage.abbonamentoStorage.entity.Abbonamento;
import it.unisa.greenbottle.storage.abbonamentoStorage.entity.Disposizione;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Categoria;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Prodotto;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Testa i metodi di AbbonamentoWrapper.
 */
class AbbonamentoWrapperTest {

  @Test
  void esponeAbbonamentoDisposizioniProdotti() {
    Abbonamento abbonamento = new Abbonamento(Abbonamento.TipoAbbonamento.GOLD,
        Abbonamento.RinnovoAbbonamento.MENSILE, Abbonamento.FrequenzaAbbonamento.SETTIMANALE,
        29.9f);
    abbonamento.setId(5L);
    Prodotto prodotto = new Prodotto("Acqua", "Naturale", null, 1.5f, 10,
        new Categoria("Bevande"));
    Disposizione disposizione = new Disposizione(3, prodotto, abbonamento);
    AbbonamentoWrapper wrapper = new AbbonamentoWrapper(abbonamento, List.of(disposizione));

    assertSame(abbonamento, wrapper.getAbbonamento());
    assertEquals(1, wrapper.getDisposizione().size());
    assertSame(disposizione, wrapper.getDisposizione().getFirst());
    assertEquals(5L, wrapper.getId());
    assertEquals(Abbonamento.TipoAbbonamento.GOLD, wrapper.getTipo());
    assertEquals(Abbonamento.FrequenzaAbbonamento.SETTIMANALE, wrapper.getFrequenza());
    assertEquals(Abbonamento.RinnovoAbbonamento.MENSILE, wrapper.getRinnovo());
    assertEquals(29.9f, wrapper.getPrezzo(), 0.001f);
    Map<Prodotto, Integer> prodotti = wrapper.getProdottiAbbonamento();
    assertEquals(1, prodotti.size());
    assertEquals(3, prodotti.get(prodotto));
    String descrizione = wrapper.toString();
    assertTrue(descrizione.contains("id=5"));
    assertTrue(descrizione.contains("GOLD"));
  }
}
