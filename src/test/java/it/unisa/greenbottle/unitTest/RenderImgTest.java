package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.catalogoControl.RenderImg;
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
 * Testa la restituzione dell'immagine di un prodotto.
 */
@ExtendWith(MockitoExtension.class)
class RenderImgTest {

  @Mock
  private ProdottoDao prodottoDao;

  @InjectMocks
  private RenderImg controller;

  @Test
  void prodottoConImmagineRestituisceImmagineHeader() {
    byte[] immagine = new byte[] {1, 2, 3};
    Prodotto prodotto = new Prodotto();
    prodotto.setImg(immagine);
    when(prodottoDao.findProdottoById(1L)).thenReturn(Optional.of(prodotto));

    ResponseEntity<byte[]> response = controller.getImage(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertArrayEquals(immagine, response.getBody());
    assertEquals("image/jpeg", response.getHeaders().getFirst("Content-Type"));
    assertEquals("3", response.getHeaders().getFirst("Content-Length"));
  }

  @Test
  void prodottoSenzaImmagineRestituisceNotFound() {
    Prodotto prodotto = new Prodotto();
    when(prodottoDao.findProdottoById(1L)).thenReturn(Optional.of(prodotto));

    ResponseEntity<byte[]> response = controller.getImage(1L);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNotNull(response);
  }

  @Test
  void prodottoAssenteRestituisceNotFound() {
    when(prodottoDao.findProdottoById(99L)).thenReturn(Optional.empty());

    ResponseEntity<byte[]> response = controller.getImage(99L);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertEquals(null, response.getBody());
  }
}
