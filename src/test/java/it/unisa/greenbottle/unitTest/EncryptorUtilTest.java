package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.greenbottle.controller.accessoControl.util.EncryptorUtil;
import org.junit.jupiter.api.Test;

/**
 * Testa la cifratura e la decifratura di stringhe con EncryptorUtil.
 */
public class EncryptorUtilTest {

  @Test
  public void cifraDecifraRestituisceTestoOriginale() {
    String testo = "PasswordSegreta1!";

    String cifrato = EncryptorUtil.encrypt(testo);

    assertNotEquals(testo, cifrato);
    assertEquals(testo, EncryptorUtil.decrypt(cifrato));
  }

  @Test
  public void cifraDecifraStringaVuota() {
    String cifrato = EncryptorUtil.encrypt("");

    assertEquals("", EncryptorUtil.decrypt(cifrato));
  }

  @Test
  public void decifraTestoNonValidoLanciaEccezione() {
    RuntimeException exception =
        assertThrows(RuntimeException.class, () -> EncryptorUtil.decrypt("!!!non-base64!!!"));

    assertTrue(exception.getMessage().contains("Errore durante la decrittografia"));
  }

  @Test
  public void cifraTestoNullLanciaEccezione() {
    RuntimeException exception =
        assertThrows(RuntimeException.class, () -> EncryptorUtil.encrypt(null));

    assertTrue(exception.getMessage().contains("Errore durante la crittografia"));
  }
}
