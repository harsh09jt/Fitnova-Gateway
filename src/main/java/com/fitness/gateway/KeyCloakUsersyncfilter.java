package com.fitness.gateway;

import com.fitness.gateway.user.RegisterRequest;
import com.fitness.gateway.user.userService;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
@Slf4j
@RequiredArgsConstructor
public class KeyCloakUsersyncfilter implements WebFilter {

    private final userService userService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {

        String userId = exchange.getRequest().getHeaders().getFirst("X-User-ID");
        String token = exchange.getRequest().getHeaders().getFirst("Authorization");

        if (userId != null && token != null) {

            return userService.validateUser(userId)
                    .flatMap(exist -> {
                        if (!exist) {
                            RegisterRequest registerRequest = getUserDetails(token);
//                            RegisterRequest registerRequest = getUserDetails(token);

                            if (registerRequest != null) {
                                return userService.registerUser(registerRequest)
                                        .then(Mono.empty());
                            } else {
                                return Mono.empty();
                            }

                        } else {
                            log.info("User already exist, Skipping sync.");
                            return Mono.empty();
                        }

                    })
                    .then(Mono.defer(() -> {
                        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                                .header("X-User-ID", userId)
                                .build();

                        return chain.filter(exchange.mutate().request(mutatedRequest).build());
                    }));
        }

        return chain.filter(exchange);
    }

    private RegisterRequest getUserDetails(String token) {

        try{
            String tokenWithoutBearer = token.replace("Bearer ", " ").trim();
            SignedJWT signedJWT = SignedJWT.parse(tokenWithoutBearer);
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            RegisterRequest RegisterRequest = new RegisterRequest();
            RegisterRequest.setEmail(claims.getStringClaim("email"));
            RegisterRequest.setKeycloackId(claims.getStringClaim("sub"));
            RegisterRequest.setPassword("dummy@123123");
            RegisterRequest.setFirstname(claims.getStringClaim("given_name"));
            RegisterRequest.setLastname(claims.getStringClaim("family_name"));
            log.info("SUB = {}", claims.getStringClaim("sub"));
            log.info("EMAIL = {}", claims.getStringClaim("email"));
            log.info("RegisterRequest = {}", RegisterRequest);

            return RegisterRequest;
        }catch(Exception e){
            e.printStackTrace();
            return null;

        }
    }
}