package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.greenbottle.controller.areaPersonaleControl.form.DataForm;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Testa le regole di validazione di DataForm.
 */
public class DataFormTest {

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

  private boolean hasMessage(Set<ConstraintViolation<DataForm>> violations, String message) {
    return violations.stream().anyMatch(violation -> violation.getMessage().equals(message));
  }

  @Test
  public void dateDiDefaultSonoValide() {
    assertTrue(validator.validate(new DataForm()).isEmpty());
  }

  @Test
  public void dataDiInizioNonValida() {
    DataForm form = new DataForm("2024/01/01", "2025-01-12");

    Set<ConstraintViolation<DataForm>> violations = validator.validate(form);

    assertEquals(1, violations.size());
    assertTrue(hasMessage(violations, "Data di inizio non valida."));
  }

  @Test
  public void dataDiFineNonValida() {
    DataForm form = new DataForm("2024-01-01", "2025/01/12");

    Set<ConstraintViolation<DataForm>> violations = validator.validate(form);

    assertEquals(1, violations.size());
    assertTrue(hasMessage(violations, "Data di fine non valida."));
  }

  @Test
  public void dataDiInizioNullNonValida() {
    DataForm form = new DataForm();
    form.setStartDate(null);

    assertEquals(1, validator.validate(form).size());
  }
}
