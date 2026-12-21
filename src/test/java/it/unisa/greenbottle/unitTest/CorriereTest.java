package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import it.unisa.greenbottle.storage.ordineStorage.entity.Corriere;
import org.junit.jupiter.api.Test;

/**
 * Testa l'entità Corriere.
 */
class CorriereTest {

  @Test
  void costruttoreImpostaCampi() {
    Corriere corriere = new Corriere("Mario", "Rossi", "3331234567");

    assertEquals("Mario", corriere.getNome());
    assertEquals("Rossi", corriere.getCognome());
    assertEquals("3331234567", corriere.getTelefono());
  }
}
