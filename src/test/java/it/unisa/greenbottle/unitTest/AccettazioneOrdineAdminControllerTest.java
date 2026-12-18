package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import it.unisa.greenbottle.controller.accessoControl.util.SessionAdmin;
import it.unisa.greenbottle.controller.ordineControl.AccettazioneOrdineAdminController;
import it.unisa.greenbottle.storage.accessoStorage.entity.Admin;
import it.unisa.greenbottle.storage.ordineStorage.dao.OrdineDao;
import it.unisa.greenbottle.storage.ordineStorage.entity.Ordine;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Testa l'accettazione di un ordine da parte dell'admin con DAO e sessione mockati.
 */
@ExtendWith(MockitoExtension.class)
public class AccettazioneOrdineAdminControllerTest {

  @Mock
  private OrdineDao ordineDao;

  @Mock
  private SessionAdmin sessionAdmin;

  @InjectMocks
  private AccettazioneOrdineAdminController controller;

  @Test
  public void idNonValidoRestituisceBadRequest() {
    ResponseEntity<?> response = controller.post("-1", "ACCETTATO");

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals("Id non valido.", response.getBody());
    verifyNoInteractions(ordineDao);
  }

  @Test
  public void ordineNonPresenteRestituisceNotFound() {
    when(ordineDao.findOrdineById(999L)).thenReturn(Optional.empty());

    ResponseEntity<?> response = controller.post("999", "ACCETTATO");

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertEquals("Ordine non presente.", response.getBody());
    verify(ordineDao, never()).save(any());
  }

  @Test
  public void ordinePresenteAggiornaStatoAdminESalva() {
    Ordine ordine = new Ordine();
    ordine.setStato(Ordine.StatoSpedizione.ELABORAZIONE);
    Admin admin = new Admin();
    admin.setId(1L);
    when(ordineDao.findOrdineById(1L)).thenReturn(Optional.of(ordine));
    when(sessionAdmin.getAdmin()).thenReturn(Optional.of(admin));

    ResponseEntity<?> response = controller.post("1", "ACCETTATO");

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("Stato dell'ordine aggiornato a: ACCETTATO", response.getBody());
    assertEquals(Ordine.StatoSpedizione.ACCETTATO, ordine.getStato());
    assertSame(admin, ordine.getAdmin());
    verify(ordineDao).save(ordine);
  }
}
