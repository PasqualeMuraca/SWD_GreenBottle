package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.greenbottle.storage.ordineStorage.entity.Ordine;
import org.junit.jupiter.api.Test;

/**
 * Testa equals e hashCode di Ordine.
 */
class OrdineEntityTest {

  @Test
  void equalsConfrontaPerId() {
    Ordine ordine = new Ordine();
    ordine.setId(10L);
    Ordine stessoId = new Ordine();
    stessoId.setId(10L);
    Ordine altroId = new Ordine();
    altroId.setId(11L);

    assertTrue(ordine.equals(ordine));
    assertFalse(ordine.equals(null));
    assertFalse(ordine.equals("test"));
    assertEquals(ordine, stessoId);
    assertNotEquals(ordine, altroId);
    assertFalse(new Ordine().equals(new Ordine()));
  }

  @Test
  void hashCodeUsaIdSePresente() {
    Ordine senzaId = new Ordine();
    Ordine conId = new Ordine();
    conId.setId(42L);

    assertEquals(0, senzaId.hashCode());
    assertEquals(Long.valueOf(42L).hashCode(), conId.hashCode());
  }
}
