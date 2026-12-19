package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.catalogoControl.ProdottoController;
import it.unisa.greenbottle.storage.catalogoStorage.dao.ProdottoDao;
import it.unisa.greenbottle.storage.catalogoStorage.entity.Prodotto;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Testa la ricerca di un prodotto tramite ProdottoController.
 */
@ExtendWith(MockitoExtension.class)
class ProdottoControllerTest {

  @Mock
  private ProdottoDao prodottoDao;

  @InjectMocks
  private ProdottoController controller;

  @Test
  void prodottoPresenteVieneRestituito() {
    Prodotto prodotto = new Prodotto();
    prodotto.setId(1L);
    when(prodottoDao.findProdottoById(1L)).thenReturn(Optional.of(prodotto));

    ResponseEntity<?> response = controller.get(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertSame(prodotto, response.getBody());
  }

  @Test
  void prodottoAssenteRestituisceNotFound() {
    when(prodottoDao.findProdottoById(99L)).thenReturn(Optional.empty());

    ResponseEntity<?> response = controller.get(99L);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertEquals("Errore: Prodotto non trovato", response.getBody());
  }
}
