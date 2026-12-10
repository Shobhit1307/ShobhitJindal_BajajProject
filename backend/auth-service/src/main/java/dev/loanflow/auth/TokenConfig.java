package dev.loanflow.auth;

import com.nimbusds.jose.jwk.*;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import java.security.interfaces.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.*;

@Configuration
class TokenConfig {
  @Bean
  BCryptPasswordEncoder passwords() {
    return new BCryptPasswordEncoder(12);
  }

  @Bean
  JwtEncoder encoder(
      @Value("${JWT_PRIVATE_KEY:file:.local/keys/private.pem}") Resource secret,
      @Value("${spring.security.oauth2.resourceserver.jwt.public-key-location}") Resource pub)
      throws Exception {
    try (var privStream = secret.getInputStream();
        var pubStream = pub.getInputStream()) {
      com.nimbusds.jose.jwk.RSAKey key =
          new com.nimbusds.jose.jwk.RSAKey.Builder(RsaKeyConverters.x509().convert(pubStream))
              .privateKey(RsaKeyConverters.pkcs8().convert(privStream))
              .build();
      return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(key)));
    }
  }
}
