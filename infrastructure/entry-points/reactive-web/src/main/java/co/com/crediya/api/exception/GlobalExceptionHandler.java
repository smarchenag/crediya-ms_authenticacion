package co.com.crediya.api.exception;

import co.com.crediya.model.exception.UsuarioExistenteException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolationException;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Order(-2)
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        HttpStatus status;
        ErrorResponse errorResponse;

        if (ex instanceof WebExchangeBindException validationEx) {
            // errores en el DTO (ej: @NotBlank, @Email)
            status = HttpStatus.BAD_REQUEST;
            List<FieldErrorResponse> messages = validationEx.getFieldErrors().stream()
                    .map(fieldError -> new FieldErrorResponse(fieldError.getField(), fieldError.getDefaultMessage()))
                    .collect(Collectors.toList());

            errorResponse = new ErrorResponse("ValidationError", status.value(), messages);

        } else if (ex instanceof ConstraintViolationException cve) {
            // errores en parámetros (ej: @Min en @PathVariable)
            status = HttpStatus.BAD_REQUEST;
            List<FieldErrorResponse> messages = cve.getConstraintViolations().stream()
                    .map(v -> new FieldErrorResponse(v.getPropertyPath().toString(), v.getMessage()))
                    .collect(Collectors.toList());

            errorResponse = new ErrorResponse("ValidationError", status.value(), messages);

        } else if (ex instanceof UsuarioExistenteException) {
            status = HttpStatus.CONFLICT;
            errorResponse = new ErrorResponse(
                    "UsuarioExistente", status.value(),
                    List.of(new FieldErrorResponse("usuario", ex.getMessage()))
            );

        } else if (ex instanceof IllegalArgumentException iae) {
            status = HttpStatus.BAD_REQUEST;
            errorResponse = new ErrorResponse(
                    "ValidationError", status.value(),
                    List.of(new FieldErrorResponse("argument", iae.getMessage()))
            );

        } else {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            errorResponse = new ErrorResponse(
                    "InternalError", status.value(),
                    List.of(new FieldErrorResponse("server",
                            "Ocurrió un error inesperado: " + ex.getClass().getName() + " - " + ex.getMessage()))
            );
        }

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        DataBufferFactory bufferFactory = exchange.getResponse().bufferFactory();
        try {
            byte[] bytes = objectMapper.writeValueAsString(errorResponse)
                    .getBytes(StandardCharsets.UTF_8);
            return exchange.getResponse().writeWith(Mono.just(bufferFactory.wrap(bytes)));
        } catch (Exception e) {
            return exchange.getResponse().setComplete();
        }
    }
}

