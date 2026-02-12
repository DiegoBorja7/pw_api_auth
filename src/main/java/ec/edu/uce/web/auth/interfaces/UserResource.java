package ec.edu.uce.web.auth.interfaces;

import jakarta.inject.Inject;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import ec.edu.uce.web.auth.application.UserService;
import ec.edu.uce.web.auth.application.representation.LoginRequest;
import ec.edu.uce.web.auth.application.representation.UserRepresentation;
import ec.edu.uce.web.auth.domain.User;
import io.smallrye.jwt.build.Jwt;

@Path("/usuarios")
public class UserResource {
    @Inject
    UserService userService;

    @ConfigProperty(name = "auth.issuer")
    String issuer;

    @ConfigProperty(name = "auth.token.ttl")
    Long ttl;

    @GET
    @Path("")
    @Produces(MediaType.APPLICATION_JSON)
    public List<User> getAllUsers() {
        return userService.findAll();
    }

    @POST
    @Path("/token")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response token(LoginRequest request) {
        // Validar que el request no sea nulo
        if (request == null || request.getUsername() == null || request.getPassword() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Username y password son requeridos")
                    .build();
        }

        // Validar las credenciales del usuario
        UserRepresentation user = userService.validateCredentials(request.getUsername(), request.getPassword());

        if (user != null) {
            String role = user.getRole();

            // Validar que el usuario sea ADMIN
            if (!"admin".equalsIgnoreCase(role)) {
                return Response.ok()
                        .entity("{\"message\": \"Usuario validado correctamente pero no tiene permisos de ADMIN\", \"hasAccess\": true, \"hasToken\": false}")
                        .build();
            }

            Instant now = Instant.now();
            Instant exp = now.plusSeconds(ttl);

            String jwt = Jwt.issuer(issuer)
                    .subject(user.getUsername()) // El subject debe ser el username (String)
                    .groups(Set.of(role)) // roles: user / admin
                    .claim("userId", user.getId())
                    .issuedAt(now)
                    .expiresAt(exp)
                    .sign();

            TokenResponse tokenResponse = new TokenResponse(jwt, exp.getEpochSecond(), role);
            return Response.ok(tokenResponse).build();
        } else {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("Credenciales inválidas")
                    .build();
        }
    }

    public static class TokenResponse {
        public String accessToken;
        public long expiresAt;
        public String role;

        public TokenResponse() {
        }

        public TokenResponse(String accessToken, long expiresAt, String role) {
            this.accessToken = accessToken;
            this.expiresAt = expiresAt;
            this.role = role;
        }
    }
}