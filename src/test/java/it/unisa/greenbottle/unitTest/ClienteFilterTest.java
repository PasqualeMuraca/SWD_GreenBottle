package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.accessoControl.util.SessionCliente;
import it.unisa.greenbottle.controller.filters.ClienteFilter;
import it.unisa.greenbottle.storage.accessoStorage.entity.Cliente;
import jakarta.servlet.FilterChain;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * Testa il filtro di accesso per il cliente.
 */
@ExtendWith(MockitoExtension.class)
class ClienteFilterTest {

  @Mock
  private SessionCliente sessionCliente;

  @Mock
  private FilterChain filterChain;

  @InjectMocks
  private ClienteFilter filter;

  @Test
  void clienteAutenticatoPassaAlController() throws Exception {
    when(sessionCliente.getCliente()).thenReturn(Optional.of(new Cliente()));
    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpServletResponse response = new MockHttpServletResponse();

    filter.doFilter(request, response, filterChain);

    verify(filterChain).doFilter(request, response);
    assertNull(response.getRedirectedUrl());
  }

  @Test
  void clienteNonAutenticatoReindirizzaAlLogin() throws Exception {
    when(sessionCliente.getCliente()).thenReturn(Optional.empty());
    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpServletResponse response = new MockHttpServletResponse();

    filter.doFilter(request, response, filterChain);

    assertEquals("/login", response.getRedirectedUrl());
    verifyNoInteractions(filterChain);
  }
}
