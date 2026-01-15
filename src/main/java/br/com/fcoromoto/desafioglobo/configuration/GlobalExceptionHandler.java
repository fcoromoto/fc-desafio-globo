package br.com.fcoromoto.desafioglobo.configuration;

import br.com.fcoromoto.desafioglobo.dto.ApiErrorResponse;
import br.com.fcoromoto.desafioglobo.exception.AssinaturaAtivaExistenteException;
import br.com.fcoromoto.desafioglobo.exception.AssinaturaNaoEncontradaException;
import br.com.fcoromoto.desafioglobo.exception.UsuarioSemAssinaturaAtivaException;
import br.com.fcoromoto.desafioglobo.exception.CobrancaNaoEncontradaException;
import br.com.fcoromoto.desafioglobo.exception.PlanoInvalidoException;
import br.com.fcoromoto.desafioglobo.exception.UsuarioNaoEncontradoException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UsuarioNaoEncontradoException.class)
    public ResponseEntity<ApiErrorResponse> handleUsuarioNaoEncontrado(
            UsuarioNaoEncontradoException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(PlanoInvalidoException.class)
    public ResponseEntity<ApiErrorResponse> handlePlanoInvalido(
            PlanoInvalidoException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(AssinaturaAtivaExistenteException.class)
    public ResponseEntity<ApiErrorResponse> handleAssinaturaAtivaExistente(
            AssinaturaAtivaExistenteException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleDataIntegrity(
            DataIntegrityViolationException ex,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.CONFLICT,
                "Violação de regra de integridade de dados",
                request
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneric(
            Exception ex,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno inesperado",
                request
        );
    }

    @ExceptionHandler(UsuarioSemAssinaturaAtivaException.class)
    public ResponseEntity<ApiErrorResponse> handleUsuarioSemAssinaturaAtiva(
            UsuarioSemAssinaturaAtivaException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNoResource(
            NoResourceFoundException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.NOT_FOUND, "Recurso não encontrado", request);
    }

    @ExceptionHandler(AssinaturaNaoEncontradaException.class)
    public ResponseEntity<ApiErrorResponse> handleAssinaturaNaoEncontrada(
            AssinaturaNaoEncontradaException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(CobrancaNaoEncontradaException.class)
    public ResponseEntity<ApiErrorResponse> handleCobrancaNaoEncontrada(
            CobrancaNaoEncontradaException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }



    private ResponseEntity<ApiErrorResponse> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request
    ) {
        ApiErrorResponse response = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.name())
                .message(message)
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(status).body(response);
    }
}
