package chuckchock_backend.common;

import jakarta.servlet.http.HttpServletRequest;
import java.time.OffsetDateTime;
import org.springframework.http.HttpStatus;

public record ApiError(
        OffsetDateTime timestamp,
        int status,
        String error,
        String mensaje,
        String path
) {
    public static ApiError of(HttpStatus s, String mensaje, HttpServletRequest req) {
        return new ApiError(
                OffsetDateTime.now(),
                s.value(),
                s.getReasonPhrase(),
                mensaje,
                req.getRequestURI()
        );
    }
}

