package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.greenbottle.controller.catalogoControl.form.FiltroForm;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Testa le regole di validazione di FiltroForm.
 */
public class FiltroFormTest {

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

  private Set<ConstraintViolation<FiltroForm>> validate(FiltroForm form) {
    return validator.validate(form);
  }

  private boolean hasMessage(Set<ConstraintViolation<FiltroForm>> violations, String message) {
    return violations.stream().anyMatch(violation -> violation.getMessage().equals(message));
  }

  @Test
  public void filtroValidoNonHaViolazioni() {
    assertTrue(validate(new FiltroForm(1L, 1f, 10f, 4f)).isEmpty());
  }

  @Test
  public void idCategoriaNonValido() {
    Set<ConstraintViolation<FiltroForm>> violations =
        validate(new FiltroForm(0L, null, null, null));

    assertEquals(1, violations.size());
    assertTrue(hasMessage(violations, "IdCategoria deve essere maggiore o uguale a 1."));
  }

  @Test
  public void prezzoMinimoNonValido() {
    Set<ConstraintViolation<FiltroForm>> violations =
        validate(new FiltroForm(null, 0f, null, null));

    assertEquals(1, violations.size());
    assertTrue(hasMessage(violations, "Prezzo minimo deve essere maggiore o uguale a 1."));
  }

  @Test
  public void prezzoMassimoNonValido() {
    Set<ConstraintViolation<FiltroForm>> violations =
        validate(new FiltroForm(null, null, 1000f, null));

    assertEquals(1, violations.size());
    assertTrue(hasMessage(violations, "Prezzo massimo deve essere minore o uguale a 999."));
  }

  @Test
  public void mediaFuoriIntervallo() {
    Set<ConstraintViolation<FiltroForm>> sottoMinimo =
        validate(new FiltroForm(null, null, null, 0f));
    Set<ConstraintViolation<FiltroForm>> sopraMassimo =
        validate(new FiltroForm(null, null, null, 6f));

    assertTrue(hasMessage(sottoMinimo, "Media deve essere almeno 1.0"));
    assertTrue(hasMessage(sopraMassimo, "Media deve essere al massimo 5.0"));
  }

  @Test
  public void prezzoMinimoMaggioreDiPrezzoMassimo() {
    Set<ConstraintViolation<FiltroForm>> violations =
        validate(new FiltroForm(null, 10f, 5f, null));

    assertEquals(1, violations.size());
    assertTrue(hasMessage(violations, "Prezzo minimo non può essere maggiore del prezzo massimo."));
    assertEquals("prezzoMinMaxValid", violations.iterator().next().getPropertyPath().toString());
  }

  @Test
  public void prezzoMinimoSenzaPrezzoMassimoValido() {
    assertTrue(validate(new FiltroForm(null, 10f, null, null)).isEmpty());
  }

  @Test
  public void valoriDiConfineValidi() {
    assertTrue(validate(new FiltroForm(1L, 1f, 999f, 1f)).isEmpty());
    assertTrue(validate(new FiltroForm(null, null, null, 5f)).isEmpty());
    assertTrue(validate(new FiltroForm(null, 10f, 10f, null)).isEmpty());
  }
}
