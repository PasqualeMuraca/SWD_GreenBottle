package it.unisa.greenbottle.unitTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unisa.greenbottle.controller.accessoControl.form.LoginForm;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class LoginFormTest {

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

  @Test
  void credenzialiValideNonHannoViolazioni() {
    LoginForm form = new LoginForm("cliente@example.com", "Password1!");

    assertTrue(validator.validate(form).isEmpty());
  }

  @Test
  void campiLoginNonValidiSonoRifiutati() {
    LoginForm form = new LoginForm("email-non-valida", "password");

    Set<ConstraintViolation<LoginForm>> violations = validator.validate(form);

    assertTrue(violations.stream()
        .anyMatch(violation -> violation.getPropertyPath().toString().equals("email")));
    assertTrue(violations.stream()
        .anyMatch(violation -> violation.getPropertyPath().toString().equals("password")));
  }
}
