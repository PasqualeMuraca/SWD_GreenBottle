package it.unisa.greenbottle.dataJPATests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.greenbottle.storage.abbonamentoStorage.dao.AbbonamentoDao;
import it.unisa.greenbottle.storage.abbonamentoStorage.dao.DisposizioneDao;
import it.unisa.greenbottle.storage.abbonamentoStorage.entity.Abbonamento;
import it.unisa.greenbottle.storage.abbonamentoStorage.entity.Disposizione;
import it.unisa.greenbottle.storage.catalogoStorage.dao.CategoriaDao;
import it.unisa.greenbottle.storage.catalogoStorage.dao.ProdottoDao;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Categoria;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Prodotto;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

/**
 * Testa la persistenza e la ricerca degli abbonamenti e delle relative disposizioni.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class AbbonamentoTest {
  @Autowired
  private AbbonamentoDao abbonamentoDao;
  @Autowired
  private DisposizioneDao disposizioneDao;
  @Autowired
  private ProdottoDao prodottoDao;
  @Autowired
  private CategoriaDao categoriaDao;

  @Test
  public void abbonamentiTier() {
    Abbonamento abbonamento1 = abbonamentoDao.save(
        new Abbonamento(Abbonamento.TipoAbbonamento.BRONZE,
            Abbonamento.RinnovoAbbonamento.SEMESTRALE, Abbonamento.FrequenzaAbbonamento.MENSILE,
            100f));
    Abbonamento abbonamento2 = abbonamentoDao.save(
        new Abbonamento(Abbonamento.TipoAbbonamento.SILVER,
            Abbonamento.RinnovoAbbonamento.BIMESTRALE,
            Abbonamento.FrequenzaAbbonamento.SETTIMANALE, 20f));
    final Abbonamento abbonamento3 = abbonamentoDao.save(
        new Abbonamento(Abbonamento.TipoAbbonamento.GOLD, Abbonamento.RinnovoAbbonamento.MENSILE,
            Abbonamento.FrequenzaAbbonamento.GIORNALIERO, 5f));

    Categoria categoriaDefault = categoriaDao.save(new Categoria("Bevande gassate"));
    Prodotto prodotto1 =
        prodottoDao.save(new Prodotto("Fanta", "Bevanda", null, 2.5f, 100, null));
    Prodotto prodotto2 =
        prodottoDao.save(new Prodotto("Coca Cola", "Bevanda", null, 1.5f, 100, null));
    Prodotto prodotto3 =
        prodottoDao.save(new Prodotto("Sprite", "Bevanda", null, 2.0f, 100, categoriaDefault));

    disposizioneDao.save(new Disposizione(1, prodotto1, abbonamento1));
    disposizioneDao.save(new Disposizione(2, prodotto2, abbonamento1));
    disposizioneDao.save(new Disposizione(3, prodotto3, abbonamento1));
    disposizioneDao.save(new Disposizione(2, prodotto1, abbonamento2));

    List<Abbonamento> abbonamentiBronze =
        abbonamentoDao.findAbbonamentoByTipo(Abbonamento.TipoAbbonamento.BRONZE);

    assertEquals(Abbonamento.TipoAbbonamento.BRONZE, abbonamentiBronze
        .getFirst()
        .getTipo());
    assertTrue(abbonamentiBronze
        .stream()
        .allMatch(abbonamento -> abbonamento.getTipo() == Abbonamento.TipoAbbonamento.BRONZE));
    assertTrue(abbonamentiBronze
        .stream()
        .anyMatch(abbonamento -> abbonamento
            .getId()
            .equals(abbonamento1.getId())));
    assertFalse(abbonamentiBronze
        .stream()
        .anyMatch(abbonamento -> abbonamento
            .getId()
            .equals(abbonamento2.getId())));

    List<Disposizione> disposizioniBronze =
        disposizioneDao.findDisposizioneByAbbonamento(abbonamento1);
    assertEquals(3, disposizioniBronze.size());
    assertEquals(1, disposizioneDao
        .findDisposizioneByAbbonamento(abbonamento2)
        .size());
    assertTrue(disposizioneDao
        .findDisposizioneByAbbonamento(abbonamento3)
        .isEmpty());
  }
}
