package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.areaPersonaleControl.util.RenderCliente;
import it.unisa.greenbottle.storage.accessoStorage.dao.ClienteDao;
import it.unisa.greenbottle.storage.accessoStorage.entity.Cliente;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Testa RenderCliente per cliente assente, immagine presente e immagine di default.
 */
@ExtendWith(MockitoExtension.class)
class RenderClienteTest {

  @Mock
  private ClienteDao clienteDao;

  @InjectMocks
  private RenderCliente renderCliente;

  @Test
  void clienteAssenteRestituisceNotFound() {
    when(clienteDao.findClienteById(99L)).thenReturn(Optional.empty());

    ResponseEntity<byte[]> response = renderCliente.getImage(99L);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
  }

  @Test
  void immaginePresenteRestituisceByteConHeader() {
    byte[] immagine = {1, 2, 3, 4};
    Cliente cliente = new Cliente();
    cliente.setImg(immagine);
    when(clienteDao.findClienteById(1L)).thenReturn(Optional.of(cliente));

    ResponseEntity<byte[]> response = renderCliente.getImage(1L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertArrayEquals(immagine, response.getBody());
    assertEquals("image/jpeg", response.getHeaders().getFirst("Content-Type"));
    assertEquals("4", response.getHeaders().getFirst("Content-Length"));
  }

  @Test
  void immagineAssenteCaricaQuellaDiDefault() {
    Cliente cliente = new Cliente();
    cliente.setImg(null);
    when(clienteDao.findClienteById(2L)).thenReturn(Optional.of(cliente));

    ResponseEntity<byte[]> response = renderCliente.getImage(2L);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertTrue(response.getBody().length > 0);
    assertEquals("image/jpeg", response.getHeaders().getFirst("Content-Type"));
    assertEquals(String.valueOf(response.getBody().length),
        response.getHeaders().getFirst("Content-Length"));
  }
}
