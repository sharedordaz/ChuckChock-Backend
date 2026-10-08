package chuckchock_backend.security.jwtservice;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.UUID;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;


@Service
@Value("${jwt.secret}")
@Value("${jwt.expiration}")
public class JwtService {
    private final String jwtSecret;
    private final long jwtExpiration; 
    public JwtService(String jwtSecret, long jwtExpiration) {
        this.jwtSecret = jwtSecret;
        this.jwtExpiration = jwtExpiration;
    }

    
    public String generateToken(UUID id, String email, String role){
            return Jwts.builder()
                    .subject(id.toString())
                    .claim("email", email)
                    .claim("role", role)
                    .issuedAt(new Date())
                    .expiration(new Date((new Date()).getTime() + jwtExpiration))
                    .signWith(SignatureAlgorithm.HS512, jwtSecret)
                    .compact();
    }
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(SignatureAlgorithm.HS512, jwtSecret)
                .parseSignedClaims(token)
                .getPayload();
    }

    private UUID extractUserId(String token){
        try{
            return UUID.fromString(extractAllClaims(token).getSubject());
        } catch (Exception e) {
            return null;
        }
    }

    private String extractEmail(String token){
        try{
            return extractAllClaims(token).get("email", String.class);
        } catch (Exception e) {
            return null;
        }
    }
    private String extractRole(String token){
        try{
            return extractAllClaims(token).get("role", String.class);
        } catch (Exception e) {
            return null;
        }
    }    

    private boolean isTokenValid(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    

}
