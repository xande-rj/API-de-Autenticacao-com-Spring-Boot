package AlexandreS.authentication.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestControllerAdvice
public class ApplicationExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<?> handleApplicationException(
            final ApplicationException exception,
            final HttpServletRequest request) {

        String guid = UUID.randomUUID().toString();
        logger.error(String.format("Erro GUID=%s; error message: %s", guid, exception));

        ApiErroResponse response = new ApiErroResponse(
                guid,
                exception.getMessage(),
                exception.getHttpStatus().value(),
                exception.getHttpStatus().name(),
                request.getRequestURI(),
                request.getMethod(),
                LocalDateTime.now(),null
        );

        return new ResponseEntity<>(response, exception.getHttpStatus());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        String guid = UUID.randomUUID().toString();
        logger.error(String.format("Erro GUID=%s; error message: %s", guid, ex));

        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error -> fieldErrors.put(error.getField(), error.getDefaultMessage()));

        ApiErroResponse response = new ApiErroResponse(
                guid,
                "Validation Failed",
                status.value(),
                HttpStatus.valueOf(status.value()).name(),
                ((ServletWebRequest) request).getRequest().getRequestURI(),
                ((ServletWebRequest) request).getRequest().getMethod(),
                LocalDateTime.now(),
                fieldErrors

        );



        return new ResponseEntity<>(response, headers, status);
    }
}
