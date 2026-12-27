package gatekeeper.analytics.config;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class SecurityConfig {
    @Bean
    JwtDecoder decoder(@Value("${JWT_SECRET}") String secret){
        var key=new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256");
        var decoder=NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("gatekeeper-api-management"));
        return decoder;
    }
    @Bean
    SecurityFilterChain security(HttpSecurity http,JwtDecoder decoder) throws Exception {
        return http.sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a->a.requestMatchers("/health").permitAll()
                .requestMatchers("/api/analytics/**").authenticated().anyRequest().denyAll())
            .oauth2ResourceServer(o->o.jwt(j->j.decoder(decoder))).build();
    }
}
