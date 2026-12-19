package it.unisa.greenbottle.dataJPATests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.greenbottle.storage.catalogoStorage.dao.CategoriaDao;
import it.unisa.greenbottle.storage.catalogoStorage.dao.ProdottoDao;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Categoria;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Prodotto;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.jpa.domain.Specification;

/**
 * Testa le query di filtro sui prodotti eseguite dal catalogo.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class CatalogoTest {

  @Autowired
  private ProdottoDao prodottoDao;

  @Autowired
  private CategoriaDao categoriaDao;

  private Categoria bevande;
  private Categoria succhi;

  /**
   * Popola il catalogo con categorie e prodotti di prova.
   */
  @BeforeEach
  public void setUp() {
    bevande = categoriaDao.save(new Categoria("Bevande gassate"));
    succhi = categoriaDao.save(new Categoria("Succhi"));

    Prodotto fanta = new Prodotto("Fanta", "Bevanda", null, 2.5f, 100, bevande);
    fanta.setMediaVoti(3.5f);
    Prodotto cocaCola = new Prodotto("Coca Cola", "Bevanda", null, 1.5f, 100, bevande);
    cocaCola.setMediaVoti(4.5f);
    Prodotto cedrata = new Prodotto("Cedrata", "Bevanda", null, 3.0f, 100, succhi);
    cedrata.setMediaVoti(2.0f);

    prodottoDao.saveAll(List.of(fanta, cocaCola, cedrata));
  }

  private Set<String> nomi(List<Prodotto> prodotti) {
    return prodotti.stream().map(Prodotto::getNome).collect(Collectors.toSet());
  }

  @Test
  public void filtraProdottiPerCategoria() {
    Specification<Prodotto> spec =
        (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("categoria"), bevande);

    List<Prodotto> risultati = prodottoDao.findAll(spec);

    assertEquals(2, risultati.size());
    assertEquals(Set.of("Fanta", "Coca Cola"), nomi(risultati));
  }

  @Test
  public void filtraProdottiPerFasciaDiPrezzo() {
    Specification<Prodotto> spec = (root, query, criteriaBuilder) -> criteriaBuilder.and(
        criteriaBuilder.equal(root.get("categoria"), bevande),
        criteriaBuilder.greaterThanOrEqualTo(root.get("prezzo"), 1.5f),
        criteriaBuilder.lessThanOrEqualTo(root.get("prezzo"), 2.5f));

    List<Prodotto> risultati = prodottoDao.findAll(spec);

    assertEquals(2, risultati.size());
    assertEquals(Set.of("Fanta", "Coca Cola"), nomi(risultati));
  }

  @Test
  public void filtraProdottiPerMediaVotiMinima() {
    Specification<Prodotto> spec = (root, query, criteriaBuilder) -> criteriaBuilder.and(
        criteriaBuilder.equal(root.get("categoria"), bevande),
        criteriaBuilder.greaterThanOrEqualTo(root.get("mediaVoti"), 4.0f));

    List<Prodotto> risultati = prodottoDao.findAll(spec);

    assertEquals(1, risultati.size());
    assertTrue(nomi(risultati).contains("Coca Cola"));
  }

  @Test
  public void nessunRisultatoSeFiltroNonTrovaProdotti() {
    Specification<Prodotto> spec = (root, query, criteriaBuilder) -> criteriaBuilder.and(
        criteriaBuilder.equal(root.get("categoria"), bevande),
        criteriaBuilder.greaterThan(root.get("prezzo"), 100.0f));

    assertTrue(prodottoDao.findAll(spec).isEmpty());
  }
}
