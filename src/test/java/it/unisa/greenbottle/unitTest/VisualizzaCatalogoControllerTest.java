package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.catalogoControl.VisualizzaCatalogoController;
import it.unisa.greenbottle.controller.catalogoControl.form.FiltroForm;
import it.unisa.greenbottle.storage.catalogoStorage.dao.CategoriaDao;
import it.unisa.greenbottle.storage.catalogoStorage.dao.ProdottoDao;
import it.unisa.greenbottle.storage.catalogoStorage.dao.RecensioneDao;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Categoria;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Prodotto;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

@ExtendWith(MockitoExtension.class)
class VisualizzaCatalogoControllerTest {

  @Mock
  private ProdottoDao prodottoDao;

  @Mock
  private CategoriaDao categoriaDao;

  @Mock
  private RecensioneDao recensioneDao;

  @Mock
  private BindingResult bindingResult;

  @InjectMocks
  private VisualizzaCatalogoController controller;

  @Test
  void filtroValidoCaricaDatiDelCatalogo() throws Exception {
    Categoria categoria = new Categoria("Bevande");
    Prodotto prodotto = new Prodotto("Acqua", "Naturale", null, 2.5f, 10, categoria);
    List<Prodotto> prodotti = List.of(prodotto);
    when(categoriaDao.findCategoriaById(1L)).thenReturn(Optional.of(categoria));
    when(prodottoDao.findAll(org.mockito.ArgumentMatchers.<Specification<Prodotto>>any()))
        .thenReturn(prodotti);
    when(categoriaDao.findAll()).thenReturn(List.of(categoria));
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(new FiltroForm(1L, 1f, 10f, 4f), bindingResult, model,
        new MockHttpServletResponse());

    assertEquals("/CatalogoView/Catalogo", view);
    assertEquals(prodotti, model.getAttribute("prodotti"));
    assertEquals(List.of(categoria), model.getAttribute("categorie"));
    assertNotNull(model.getAttribute("filterForm"));
    verify(prodottoDao).findAll(org.mockito.ArgumentMatchers.<Specification<Prodotto>>any());
  }

  @Test
  void filtroNonValidoRestituisceErrore() throws Exception {
    when(bindingResult.hasErrors()).thenReturn(true);
    when(bindingResult.getFieldErrors()).thenReturn(
        List.of(new FieldError("filtroForm", "prezzoMin",
            "Prezzo minimo deve essere maggiore o uguale a 1.")));
    MockHttpServletResponse response = new MockHttpServletResponse();
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(new FiltroForm(null, -5f, null, null), bindingResult, model,
        response);

    assertEquals("error", view);
    assertEquals(400, response.getStatus());
    assertEquals("Prezzo minimo deve essere maggiore o uguale a 1.", model.getAttribute("message"));
    verifyNoInteractions(prodottoDao);
  }

  @Test
  void prezzoMinimoMaggioreDiPrezzoMassimoRestituisceErrore() throws Exception {
    MockHttpServletResponse response = new MockHttpServletResponse();
    ExtendedModelMap model = new ExtendedModelMap();

    String view = controller.get(new FiltroForm(null, 10f, 5f, null), bindingResult, model,
        response);

    assertEquals("error", view);
    assertEquals(400, response.getStatus());
    assertEquals("Prezzo minimo non può essere maggiore del prezzo massimo.",
        model.getAttribute("message"));
    verifyNoInteractions(prodottoDao);
  }

  @Test
  void filtroSoloPrezzoMinimoCostruisceLaSpecifica() throws Exception {
    Specification<Prodotto> spec = eseguiValutaSpecifica(new FiltroForm(null, 2f, null, null));
    Root<Prodotto> root = Mockito.mock(Root.class);
    CriteriaBuilder cb = Mockito.mock(CriteriaBuilder.class);
    Path<Float> path = Mockito.mock(Path.class);
    Predicate predicate = Mockito.mock(Predicate.class);
    Mockito.doReturn(path).when(root).get("prezzo");
    when(cb.greaterThanOrEqualTo(ArgumentMatchers.<Expression<Float>>any(),
        ArgumentMatchers.eq(2f))).thenReturn(predicate);

    assertEquals(predicate, spec.toPredicate(root, Mockito.mock(CriteriaQuery.class), cb));
    verify(root).get("prezzo");
    verify(cb).greaterThanOrEqualTo(ArgumentMatchers.<Expression<Float>>any(),
        ArgumentMatchers.eq(2f));
  }

  @Test
  void filtroSoloPrezzoMassimoCostruisceLaSpecifica() throws Exception {
    Specification<Prodotto> spec = eseguiValutaSpecifica(new FiltroForm(null, null, 8f, null));
    Root<Prodotto> root = Mockito.mock(Root.class);
    CriteriaBuilder cb = Mockito.mock(CriteriaBuilder.class);
    Path<Float> path = Mockito.mock(Path.class);
    Predicate predicate = Mockito.mock(Predicate.class);
    Mockito.doReturn(path).when(root).get("prezzo");
    when(cb.lessThanOrEqualTo(ArgumentMatchers.<Expression<Float>>any(),
        ArgumentMatchers.eq(8f))).thenReturn(predicate);

    assertEquals(predicate, spec.toPredicate(root, Mockito.mock(CriteriaQuery.class), cb));
    verify(root).get("prezzo");
    verify(cb).lessThanOrEqualTo(ArgumentMatchers.<Expression<Float>>any(),
        ArgumentMatchers.eq(8f));
  }

  @Test
  void filtroSoloMediaCostruisceLaSpecifica() throws Exception {
    Specification<Prodotto> spec = eseguiValutaSpecifica(new FiltroForm(null, null, null, 4f));
    Root<Prodotto> root = Mockito.mock(Root.class);
    CriteriaBuilder cb = Mockito.mock(CriteriaBuilder.class);
    Path<Float> path = Mockito.mock(Path.class);
    Predicate predicate = Mockito.mock(Predicate.class);
    Mockito.doReturn(path).when(root).get("mediaVoti");
    when(cb.greaterThanOrEqualTo(ArgumentMatchers.<Expression<Float>>any(),
        ArgumentMatchers.eq(4f))).thenReturn(predicate);

    assertEquals(predicate, spec.toPredicate(root, Mockito.mock(CriteriaQuery.class), cb));
    verify(root).get("mediaVoti");
    verify(cb).greaterThanOrEqualTo(ArgumentMatchers.<Expression<Float>>any(),
        ArgumentMatchers.eq(4f));
  }

  @Test
  void filtroSoloCategoriaCostruisceLaSpecifica() throws Exception {
    Categoria categoria = new Categoria("Bevande");
    when(categoriaDao.findCategoriaById(1L)).thenReturn(Optional.of(categoria));

    Specification<Prodotto> spec = eseguiValutaSpecifica(new FiltroForm(1L, null, null, null));
    Root<Prodotto> root = Mockito.mock(Root.class);
    CriteriaBuilder cb = Mockito.mock(CriteriaBuilder.class);
    Path<Categoria> path = Mockito.mock(Path.class);
    Predicate predicate = Mockito.mock(Predicate.class);
    Mockito.doReturn(path).when(root).get("categoria");
    when(cb.equal(ArgumentMatchers.any(Expression.class), ArgumentMatchers.eq(categoria)))
        .thenReturn(predicate);

    assertEquals(predicate, spec.toPredicate(root, Mockito.mock(CriteriaQuery.class), cb));
    verify(root).get("categoria");
    verify(cb).equal(ArgumentMatchers.any(Expression.class), ArgumentMatchers.eq(categoria));
  }

  @Test
  void categoriaAssenteInterrompeLaRicerca() throws Exception {
    when(categoriaDao.findCategoriaById(77L)).thenReturn(Optional.empty());
    MockHttpServletResponse response = new MockHttpServletResponse();

    String view = controller.get(new FiltroForm(77L, null, null, null), bindingResult,
        new ExtendedModelMap(), response);

    assertEquals("error", view);
    assertEquals(404, response.getStatus());
    verify(prodottoDao, never())
        .findAll(org.mockito.ArgumentMatchers.<Specification<Prodotto>>any());
  }

  private Specification<Prodotto> eseguiValutaSpecifica(FiltroForm form) throws Exception {
    when(prodottoDao.findAll(ArgumentMatchers.<Specification<Prodotto>>any()))
        .thenReturn(List.of());
    when(categoriaDao.findAll()).thenReturn(List.of());

    controller.get(form, bindingResult, new ExtendedModelMap(), new MockHttpServletResponse());

    ArgumentCaptor<Specification<Prodotto>> captor = ArgumentCaptor.forClass(Specification.class);
    verify(prodottoDao).findAll(captor.capture());
    return captor.getValue();
  }
}
