package dev.loanflow.auth;

import java.time.*;
import java.math.*;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import static org.springframework.http.HttpStatus.*;

@RestController @RequestMapping("/api/v1/auth")
class AuthController {
    private final IdentityService service;
    AuthController(IdentityService service) { this.service = service; }

    @PostMapping("/register") @ResponseStatus(CREATED)
    IdentityService.UserView register(@Valid @RequestBody Credentials body) { return service.register(body); }
    @PostMapping("/login")
    IdentityService.Session login(@Valid @RequestBody Credentials body) { return service.login(body); }

}
