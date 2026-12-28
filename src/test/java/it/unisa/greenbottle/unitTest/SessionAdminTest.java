package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.accessoControl.util.SessionAdmin;
import it.unisa.greenbottle.storage.accessoStorage.dao.AdminDao;
import it.unisa.greenbottle.storage.accessoStorage.entity.Admin;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Testa SessionAdmin.
 */
@ExtendWith(MockitoExtension.class)
class SessionAdminTest {

  @Mock
  private AdminDao adminDao;

  @InjectMocks
  private SessionAdmin sessionAdmin;

  @Test
  void sessioneVuotaRestituisceOptionalVuoto() {
    assertTrue(sessionAdmin.getAdmin().isEmpty());
    verifyNoInteractions(adminDao);
  }

  @Test
  void setAdminCaricaAdminPerId() {
    Admin admin = new Admin();
    admin.setId(5L);
    admin.setEmail("admin@example.com");
    when(adminDao.findById(5L)).thenReturn(Optional.of(admin));

    sessionAdmin.setAdmin(admin);

    assertEquals(Optional.of(admin), sessionAdmin.getAdmin());
    verify(adminDao).findById(5L);
  }

  @Test
  void setAdminNullSvuotaLaSessione() {
    Admin admin = new Admin();
    admin.setId(5L);
    sessionAdmin.setAdmin(admin);

    sessionAdmin.setAdmin(null);

    assertTrue(sessionAdmin.getAdmin().isEmpty());
  }

  @Test
  void emptyAdminSvuotaLaSessione() {
    Admin admin = new Admin();
    admin.setId(6L);
    when(adminDao.findById(6L)).thenReturn(Optional.of(admin));
    sessionAdmin.setAdmin(admin);
    assertEquals(Optional.of(admin), sessionAdmin.getAdmin());

    sessionAdmin.emptyAdmin();

    assertTrue(sessionAdmin.getAdmin().isEmpty());
  }
}
