package dev.loanflow.auth;

import static org.springframework.http.HttpStatus.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.*;
import java.time.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
class AuthController {
  private final IdentityService service;

  AuthController(IdentityService service) {
    this.service = service;
  }

  @PostMapping("/register")
  @ResponseStatus(CREATED)
  IdentityService.Registration register(@Valid @RequestBody Credentials body) {
    return service.register(body);
  }

  @PostMapping("/officers")
  @ResponseStatus(CREATED)
  IdentityService.UserView createOfficer(@Valid @RequestBody Credentials body) {
    return service.createOfficer(body);
  }

  @PostMapping("/login")
  IdentityService.Session login(@Valid @RequestBody Credentials body) {
    return service.login(body);
  }
}
