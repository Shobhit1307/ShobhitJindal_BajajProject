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
    when(repo.saveAndFlush(any(Identity.class))).thenAnswer(call -> {
      Identity account = call.getArgument(0); account.id = 19L; return account;
    });
    var signer = mock(org.springframework.security.oauth2.jwt.JwtEncoder.class);
    var jwt = mock(org.springframework.security.oauth2.jwt.Jwt.class);
    when(jwt.getTokenValue()).thenReturn("signed-test-token");
    when(signer.encode(any())).thenReturn(jwt);
    var service = new IdentityService(repo, encoder, signer);
    var input = new Credentials("A@EXAMPLE.TEST", "fictional-password");
    var view = service.register(input);
    assertEquals("CUSTOMER", view.role());
    assertEquals("signed-test-token", view.accessToken());
    assertEquals(1800, view.expiresIn());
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
