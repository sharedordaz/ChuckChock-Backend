package chuckchock_backend.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@Getter
public class BusinessException extends RuntimeException {
    private final HttpStatus status;
    public BusinessException(string message)
        this(message, HttpStatus.BAD_REQUEST);
    } 
    public BusinessException(string message, HttpStatus status) {
        super(message);
        this.status = status;
    }  
}
