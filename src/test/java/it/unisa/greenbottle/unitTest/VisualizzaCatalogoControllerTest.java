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
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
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
}
