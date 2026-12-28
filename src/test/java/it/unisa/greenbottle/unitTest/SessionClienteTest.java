package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.accessoControl.util.SessionCliente;
import it.unisa.greenbottle.storage.accessoStorage.dao.ClienteDao;
import it.unisa.greenbottle.storage.accessoStorage.entity.Cliente;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Testa SessionCliente.
 */
@ExtendWith(MockitoExtension.class)
class SessionClienteTest {

  @Mock
  private ClienteDao clienteDao;

  @InjectMocks
  private SessionCliente sessionCliente;

  @Test
  void sessioneVuotaRestituisceOptionalVuoto() {
    assertTrue(sessionCliente.getCliente().isEmpty());
    verifyNoInteractions(clienteDao);
  }

  @Test
  void setClienteCaricaClientePerId() {
    Cliente cliente = new Cliente();
    cliente.setId(4L);
    cliente.setEmail("cliente@example.com");
    when(clienteDao.findClienteById(4L)).thenReturn(Optional.of(cliente));

    sessionCliente.setCliente(cliente);

    assertEquals(Optional.of(cliente), sessionCliente.getCliente());
    verify(clienteDao).findClienteById(4L);
  }

  @Test
  void setClienteNullSvuotaLaSessione() {
    Cliente cliente = new Cliente();
    cliente.setId(4L);
    sessionCliente.setCliente(cliente);

    sessionCliente.setCliente(null);

    assertTrue(sessionCliente.getCliente().isEmpty());
  }

  @Test
  void emptyClienteSvuotaLaSessione() {
    Cliente cliente = new Cliente();
    cliente.setId(8L);
    when(clienteDao.findClienteById(8L)).thenReturn(Optional.of(cliente));
    sessionCliente.setCliente(cliente);
    assertEquals(Optional.of(cliente), sessionCliente.getCliente());

    sessionCliente.emptyCliente();

    assertTrue(sessionCliente.getCliente().isEmpty());
  }
}
