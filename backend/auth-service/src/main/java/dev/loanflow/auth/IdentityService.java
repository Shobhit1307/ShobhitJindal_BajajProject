package dev.loanflow.auth;

import static org.springframework.http.HttpStatus.*;

import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Service
class IdentityService {
  private final IdentityRepository users;
  private final org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder passwords;
  private final org.springframework.security.oauth2.jwt.JwtEncoder encoder;

  IdentityService(
      IdentityRepository users,
      org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder passwords,
      org.springframework.security.oauth2.jwt.JwtEncoder encoder) {
    this.users = users;
    this.passwords = passwords;
    this.encoder = encoder;
  }

  record UserView(Long id, String email, String role) {}

  record Session(String accessToken, String role, long expiresIn) {}

  record Registration(Long id, String email, String role, String accessToken, long expiresIn) {}

  @Transactional
  Registration register(Credentials input) {
    var user = create(input, "CUSTOMER");
    var session = issue(user.id(), user.role());
    return new Registration(user.id(), user.email(), user.role(), session.accessToken(), session.expiresIn());
  }

  @Transactional
  UserView createOfficer(Credentials input) {
    return create(input, "LOAN_OFFICER");
  }

  private UserView create(Credentials input, String role) {
    if (input.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
      throw new ResponseStatusException(BAD_REQUEST, "Password exceeds 72 UTF-8 bytes");
    var u = new Identity();
    u.email = input.email().strip().toLowerCase(Locale.ROOT);
    u.passwordHash = passwords.encode(input.password());
    u.role = role;
    u.accountStatus = "ACTIVE";
    u.createdAt = u.updatedAt = LocalDateTime.now(ZoneOffset.UTC);
    users.saveAndFlush(u);
    return new UserView(u.id, u.email, u.role);
  }

  @Transactional
  void provision(String email, String password, String role) {
    if (users.findByEmail(email).isEmpty()) create(new Credentials(email, password), role);
  }

  Session login(Credentials input) {
    var u =
        users
            .findByEmail(input.email().strip().toLowerCase(Locale.ROOT))
            .filter(
                x ->
                    x.accountStatus.equals("ACTIVE")
                        && passwords.matches(input.password(), x.passwordHash))
            .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Invalid credentials"));
    return issue(u.id, u.role);
  }

  private Session issue(Long id, String role) {
    var now = Instant.now();
    var claims =
        org.springframework.security.oauth2.jwt.JwtClaimsSet.builder()
            .subject(id.toString())
            .issuer("loanflow-auth")
            .issuedAt(now)
            .expiresAt(now.plusSeconds(1800))
            .claim("scope", role)
            .build();
    return new Session(
        encoder
            .encode(org.springframework.security.oauth2.jwt.JwtEncoderParameters.from(claims))
            .getTokenValue(),
        role,
        1800);
  }
}
