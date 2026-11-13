package chuckchock_backend.security;

import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

//curl http://localhost:8080/token-demo

@RestController
public class TestTokenController {

    private final JwtService jwtService;

    public TestTokenController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @GetMapping("/token-demo")
    public String tokenDemo() {
        return jwtService.generateToken(
                UUID.randomUUID(),
                "demo@email.com",
                "ROLE_ADMIN"
        );
    }
}