package edu.fra.uas.api_gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.security.Key;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    @Value("${jwt.secret}")
    private String secret;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        // 1. Ausnahme für Login und Registrierung (die brauchen natürlich noch kein Token)
        if (path.startsWith("/api/auth/login") || path.startsWith("/api/auth/register")) {
            return chain.filter(exchange);
        }

        // 2. Prüfen, ob der Authorization-Header existiert
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete(); // Blockiert den Request
        }

        // 3. Token extrahieren und validieren
        String token = authHeader.substring(7); // "Bearer " abschneiden
        try {
            Key key = Keys.hmacShaKeyFor(secret.getBytes());
            
            // Wenn das Token manipuliert oder abgelaufen ist, wirft dies eine Exception
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            // 4. Rolle und ID aus dem Token holen
            String role = claims.get("role", String.class);
            String linkedId = claims.get("linkedId", String.class);

            // 5. Manipulation der Header: Wir fügen X-ROLE und X-OWNER-ID sicher in den Request ein!
            // Eventuell vom Frontend gefälschte Header werden hiermit überschrieben.
            ServerHttpRequest modifiedRequest = exchange.getRequest().mutate()
                    .header("X-ROLE", role)
                    .header("X-OWNER-ID", linkedId != null ? linkedId : "")
                    .build();

            // 6. Request an den entsprechenden Microservice weiterleiten
            return chain.filter(exchange.mutate().request(modifiedRequest).build());

        } catch (Exception e) {
            // Token ungültig
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -1; // Filter wird ganz früh in der Kette ausgeführt
    }
}