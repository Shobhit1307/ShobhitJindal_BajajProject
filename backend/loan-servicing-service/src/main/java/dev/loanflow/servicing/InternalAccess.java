package dev.loanflow.servicing;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static java.nio.charset.StandardCharsets.UTF_8;

@Component
class InternalAccess {
    private final byte[] secret;
    InternalAccess(@Value("${INTERNAL_TOKEN}") String token) {
        if (token.length() < 32) throw new IllegalArgumentException("Internal credential too short");
        secret = token.getBytes(UTF_8);
    }
    void verify(String supplied) {
        if (!java.security.MessageDigest.isEqual(secret, supplied.getBytes(UTF_8)))
            throw new ResponseStatusException(FORBIDDEN, "Service credential required");
    }
}
