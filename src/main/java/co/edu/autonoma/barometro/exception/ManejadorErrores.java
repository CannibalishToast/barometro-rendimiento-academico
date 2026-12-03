package co.edu.autonoma.barometro.exception;

import co.edu.autonoma.barometro.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Convierte los errores en respuestas del contrato: 400 con el dato que falla o la
 * regla incumplida, 403 cuando la materia no es del estudiante y 404 cuando el
 * recurso no existe. Las validaciones se hacen en el backend (RNF-04).
 */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse datoInvalido(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse("Los datos enviados no son válidos.");
        return new ErrorResponse(mensaje);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse cuerpoIlegible(HttpMessageNotReadableException ex) {
        return new ErrorResponse("El formato de los datos enviados no es válido.");
    }

    // Un dato de la dirección que no se puede leer, por ejemplo ?estado=OTRO (RF-07)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse parametroInvalido(MethodArgumentTypeMismatchException ex) {
        return new ErrorResponse("El valor de '" + ex.getName() + "' no es válido.");
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse noEncontrado(RecursoNoEncontradoException ex) {
        return new ErrorResponse(ex.getMessage());
    }

    @ExceptionHandler(ReglaDeNegocioException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse reglaIncumplida(ReglaDeNegocioException ex) {
        return new ErrorResponse(ex.getMessage());
    }

    @ExceptionHandler(SinPermisoException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse sinPermiso(SinPermisoException ex) {
        return new ErrorResponse(ex.getMessage());
    }
}
