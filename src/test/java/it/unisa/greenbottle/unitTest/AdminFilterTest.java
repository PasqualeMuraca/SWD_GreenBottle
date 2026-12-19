package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.accessoControl.util.SessionAdmin;
import it.unisa.greenbottle.controller.filters.AdminFilter;
import it.unisa.greenbottle.storage.accessoStorage.entity.Admin;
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
 * Testa il filtro di accesso per l'admin.
 */
@ExtendWith(MockitoExtension.class)
class AdminFilterTest {

  @Mock
  private SessionAdmin sessionAdmin;

  @Mock
  private FilterChain filterChain;

  @InjectMocks
  private AdminFilter filter;

  @Test
  void adminAutenticatoPassaAlController() throws Exception {
    when(sessionAdmin.getAdmin()).thenReturn(Optional.of(new Admin()));
    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpServletResponse response = new MockHttpServletResponse();

    filter.doFilter(request, response, filterChain);

    verify(filterChain).doFilter(request, response);
    assertNull(response.getRedirectedUrl());
  }

  @Test
  void adminNonAutenticatoReindirizzaAlLoginAdmin() throws Exception {
    when(sessionAdmin.getAdmin()).thenReturn(Optional.empty());
    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpServletResponse response = new MockHttpServletResponse();

    filter.doFilter(request, response, filterChain);

    assertEquals("/loginAdmin", response.getRedirectedUrl());
    verifyNoInteractions(filterChain);
  }
}
