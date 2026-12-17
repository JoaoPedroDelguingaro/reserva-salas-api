package com.jptech.reservas.exception;

import com.jptech.reservas.dto.ErroResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // metodo auxiliar: monta o ErroResponse e devolve a resposta
    private ResponseEntity<ErroResponse> montar(HttpStatus status, String mensagem,
                                                HttpServletRequest request, String campo) {
        var erro = new ErroResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                request.getRequestURI(),
                campo
        );
        return ResponseEntity.status(status).body(erro);
    }

    @ExceptionHandler(ValidacaoException.class)
    public ResponseEntity<ErroResponse> tratarValidacao(ValidacaoException e, HttpServletRequest request){
        return montar(HttpStatus.BAD_REQUEST, e.getMessage(), request, null);
    }

    @ExceptionHandler(NaoEncontradoException.class)
    public ResponseEntity<ErroResponse> tratarNaoEncontrado(NaoEncontradoException e, HttpServletRequest request){
        return montar(HttpStatus.NOT_FOUND, e.getMessage(), request, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> tratarValid(MethodArgumentNotValidException e, HttpServletRequest request){
        var erroCampo = e.getBindingResult().getFieldError();
        return montar(HttpStatus.BAD_REQUEST, erroCampo.getDefaultMessage(), request,erroCampo.getField());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarJsonIlegivel(HttpMessageNotReadableException e,
                                                           HttpServletRequest request) {
        var mensagem = "Corpo da requisição inválido ou com tipo/formato incorreto "
                + "(ex.: datas devem seguir yyyy-MM-ddTHH:mm:ss, como 2026-12-20T10:00:00)";
        return montar(HttpStatus.BAD_REQUEST, mensagem, request, null);
    }
}

