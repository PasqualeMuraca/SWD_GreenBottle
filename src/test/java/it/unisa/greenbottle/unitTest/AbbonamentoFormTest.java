package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.greenbottle.controller.abbonamentoControl.form.AbbonamentoForm;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Testa le regole di validazione di AbbonamentoForm.
 */
public class AbbonamentoFormTest {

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

  private AbbonamentoForm formValido() {
    return new AbbonamentoForm(1L, "1234-5678-9012-3456", "12/27", "123", "Mario Rossi");
  }

  private Set<ConstraintViolation<AbbonamentoForm>> validate(AbbonamentoForm form) {
    return validator.validate(form);
  }

  private boolean hasMessage(Set<ConstraintViolation<AbbonamentoForm>> violations,
                             String message) {
    return violations.stream().anyMatch(violation -> violation.getMessage().equals(message));
  }

  @Test
  public void abbonamentoValidoNonHaViolazioni() {
    assertTrue(validate(formValido()).isEmpty());
  }

  @Test
  public void numeroCartaNonValido() {
    AbbonamentoForm form = formValido();
    form.setNumeroCarta("00000000000000000");

    assertTrue(hasMessage(validate(form), "Numero di carta non valido."));
  }

  @Test
  public void dataScadenzaNonValida() {
    AbbonamentoForm form = formValido();
    form.setDataScadenza("99/99");

    assertTrue(hasMessage(validate(form), "Data di scadenza della carta non valida."));
  }

  @Test
  public void cvvNonValido() {
    AbbonamentoForm form = formValido();
    form.setCvv("00C");

    assertTrue(hasMessage(validate(form), "CVV non valido."));
  }

  @Test
  public void nomeTitolareNonValido() {
    AbbonamentoForm form = formValido();
    form.setNomeTitolare("C32");

    assertTrue(hasMessage(validate(form), "Nome del titolare della carta non valido."));
  }
}
