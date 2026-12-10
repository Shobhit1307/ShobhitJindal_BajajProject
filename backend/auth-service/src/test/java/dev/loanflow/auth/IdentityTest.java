package dev.loanflow.auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.http.HttpStatus.*;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.*;

class IdentityTest {
  @Test
  void publicRegistrationHashesPasswordNormalizesEmailAndAssignsCustomer() {
    var repo = mock(IdentityRepository.class);
    var encoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder(4);
    var service =
        new IdentityService(
            repo, encoder, mock(org.springframework.security.oauth2.jwt.JwtEncoder.class));
    var input = new Credentials("A@EXAMPLE.TEST", "fictional-password");
    var view = service.register(input);
    assertEquals("CUSTOMER", view.role());
    assertEquals("a@example.test", view.email());
    var captor = org.mockito.ArgumentCaptor.forClass(Identity.class);
    verify(repo).saveAndFlush(captor.capture());
    assertTrue(encoder.matches(input.password(), captor.getValue().passwordHash));
  }

  @Test
  void credentialsRequireEmailAndLongPassword() {
    try (var factory = jakarta.validation.Validation.buildDefaultValidatorFactory()) {
      assertEquals(2, factory.getValidator().validate(new Credentials("no-email", "short")).size());
    }
  }
}
