package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.greenbottle.controller.filters.AdminConfigFilter;
import it.unisa.greenbottle.controller.filters.AdminFilter;
import it.unisa.greenbottle.controller.filters.ClienteConfigFilter;
import it.unisa.greenbottle.controller.filters.ClienteFilter;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

/**
 * Testa la registrazione dei filtri sui percorsi protetti.
 */
@ExtendWith(MockitoExtension.class)
class FilterConfigTest {

  @Mock
  private AdminFilter adminFilter;

  @Mock
  private ClienteFilter clienteFilter;

  @InjectMocks
  private AdminConfigFilter adminConfigFilter;

  @InjectMocks
  private ClienteConfigFilter clienteConfigFilter;

  @Test
  void filtroAdminCopreSoloPercorsiAdmin() {
    FilterRegistrationBean<AdminFilter> registration = adminConfigFilter.filterBeanAdmin();

    assertSame(adminFilter, registration.getFilter());
    assertTrue(registration.getUrlPatterns().containsAll(Set.of("/admin", "/admin/*")));
  }

  @Test
  void filtroClienteCopreAreaPersonaleCarrello() {
    FilterRegistrationBean<ClienteFilter> registration = clienteConfigFilter.filterBeanCliente();

    assertSame(clienteFilter, registration.getFilter());
    assertTrue(registration.getUrlPatterns()
        .containsAll(Set.of("/areaPersonale", "/areaPersonale/*", "/carrello")));
  }
}
