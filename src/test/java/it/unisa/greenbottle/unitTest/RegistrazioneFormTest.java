package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.greenbottle.controller.accessoControl.form.RegistrazioneForm;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Testa le regole di validazione di RegistrazioneForm.
 */
public class RegistrazioneFormTest {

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

  private RegistrazioneForm formValido() {
    return new RegistrazioneForm("Giancarlo", "Toronto", "giancarlo.toronto@gmail.com",
        "Password1!");
  }

  private Set<ConstraintViolation<RegistrazioneForm>> validate(RegistrazioneForm form) {
    return validator.validate(form);
  }

  private boolean hasMessage(Set<ConstraintViolation<RegistrazioneForm>> violations,
                             String message) {
    return violations.stream().anyMatch(violation -> violation.getMessage().equals(message));
  }

  @Test
  public void registrazioneValidaNonHaViolazioni() {
    assertTrue(validate(formValido()).isEmpty());
  }

  @Test
  public void nomeVuoto() {
    RegistrazioneForm form = formValido();
    form.setNome("");

    assertTrue(hasMessage(validate(form), "Nome vuoto."));
  }

  @Test
  public void nomeConFormatoErrato() {
    RegistrazioneForm form = formValido();
    form.setNome("Gian@carlo");

    assertTrue(hasMessage(validate(form), "Nome non rispetta il formato."));
  }

  @Test
  public void cognomeConFormatoErrato() {
    RegistrazioneForm form = formValido();
    form.setCognome("Toron@to");

    assertTrue(hasMessage(validate(form), "Cognome non rispetta il formato."));
  }

  @Test
  public void emailConFormatoErrato() {
    RegistrazioneForm form = formValido();
    form.setEmail("giancarlo#gmail.com");

    assertTrue(hasMessage(validate(form), "Formato Email errato."));
  }

  @Test
  public void emailTroppoLunga() {
    RegistrazioneForm form = formValido();
    form.setEmail("a".repeat(320) + "@gmail.com");

    assertTrue(hasMessage(validate(form), "Dimensione Email errata."));
  }

  @Test
  public void passwordNonValida() {
    RegistrazioneForm form = formValido();
    form.setPassword("ciao");

    assertTrue(validate(form).stream().anyMatch(violation -> violation.getMessage()
        .startsWith("La Password deve contenere almeno una lettera minuscola")));
  }

  @Test
  public void passwordTroppoLunga() {
    RegistrazioneForm form = formValido();
    form.setPassword("Aa1@" + "a".repeat(29));

    assertTrue(hasMessage(validate(form), "Dimensione Password errata."));
  }

  @Test
  public void passwordDiLunghezzaMinimaValida() {
    RegistrazioneForm form = formValido();
    form.setPassword("Ab1@cdef");

    assertTrue(validate(form).isEmpty());
  }

  @Test
  public void passwordAllaLunghezzaMassimaValida() {
    RegistrazioneForm form = formValido();
    form.setPassword("Aa1@" + "a".repeat(28));

    assertTrue(validate(form).isEmpty());
  }

  @Test
  public void nomeAllaLunghezzaMassimaValida() {
    RegistrazioneForm form = formValido();
    form.setNome("a".repeat(30));

    assertTrue(validate(form).isEmpty());
  }

  @Test
  public void nomeTroppoLungo() {
    RegistrazioneForm form = formValido();
    form.setNome("a".repeat(31));

    assertTrue(hasMessage(validate(form), "Dimensione Nome errata."));
  }

  @Test
  public void emailAllaLunghezzaMassimaValida() {
    RegistrazioneForm form = formValido();
    String locale = "a".repeat(64);
    String dominio = "b".repeat(60) + "." + "b".repeat(60) + "." + "b".repeat(60) + "."
        + "b".repeat(60) + "." + "c".repeat(6) + ".com";
    form.setEmail(locale + "@" + dominio);

    assertEquals(319, form.getEmail().length());
    assertTrue(validate(form).isEmpty(),
        "Email di 319 caratteri deve essere valida: " + validate(form));
  }
}
