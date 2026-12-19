package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.greenbottle.controller.ordineControl.form.OrdineForm;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Testa le regole di validazione di OrdineForm.
 */
public class OrdineFormTest {

  private static ValidatorFactory factory;
  private static Validator validator;

  @BeforeAll
  static void setUp() {
    factory = Validation.buildDefaultValidatorFactory();
    validator = factory.getValidator();
  }

  @AfterAll
  static void tearDown() {
    factory.close();
  }

  private OrdineForm formValido() {
    return new OrdineForm("1234-5678-9012-3456", "12/27", "123", "Mario Rossi", 1L, false, false,
        "Consegna al primo piano");
  }

  private Set<ConstraintViolation<OrdineForm>> validate(OrdineForm form) {
    return validator.validate(form);
  }

  private boolean hasMessage(Set<ConstraintViolation<OrdineForm>> violations, String message) {
    return violations.stream().anyMatch(violation -> violation.getMessage().equals(message));
  }

  @Test
  public void ordineValidoNonHaViolazioni() {
    assertTrue(validate(formValido()).isEmpty());
  }

  @Test
  public void numeroCartaNonValido() {
    OrdineForm form = formValido();
    form.setNumeroCarta("1234-5678");

    assertTrue(hasMessage(validate(form), "Numero di carta non valido."));
  }

  @Test
  public void dataScadenzaNonValida() {
    OrdineForm form = formValido();
    form.setDataScadenza("13/27");

    assertTrue(hasMessage(validate(form), "Data di scadenza della carta non valida."));
  }

  @Test
  public void cvvNonValido() {
    OrdineForm form = formValido();
    form.setCvv("12");

    assertTrue(hasMessage(validate(form), "cvv non valido."));
  }

  @Test
  public void nomeTitolareNonValido() {
    OrdineForm form = formValido();
    form.setNomeTitolare("Mario123");

    assertTrue(hasMessage(validate(form), "Nome del titolare della carta non valido."));
  }

  @Test
  public void indirizzoNonValido() {
    OrdineForm form = formValido();
    form.setIndirizzo(0L);

    assertTrue(hasMessage(validate(form), "Indirizzo non valido."));
  }

  @Test
  public void descrizioneSupportoTroppoLunga() {
    OrdineForm form = formValido();
    form.setDescrizioneSupporto("a".repeat(301));

    assertTrue(hasMessage(validate(form), "Descrizione supporto troppo lunga."));
  }

  @Test
  public void descrizioneAllaLunghezzaMassimaValida() {
    OrdineForm form = formValido();
    form.setDescrizioneSupporto("a".repeat(300));

    assertTrue(validate(form).isEmpty());
  }

  @Test
  public void campiObbligatoriMancanti() {
    OrdineForm form = new OrdineForm(null, null, null, null, null, null, null, null);

    assertEquals(7, validate(form).stream()
        .filter(violation -> !violation.getPropertyPath().toString().equals("descrizioneSupporto"))
        .count());
  }

  @Test
  public void valoriDiDefaultPerCampiNull() {
    OrdineForm form = new OrdineForm("1234-5678-9012-3456", "12/27", "123", "Mario Rossi", 1L,
        null, null, null);

    assertFalse(form.getIsSupporto());
    assertEquals("", form.getDescrizioneSupporto());
  }
}
