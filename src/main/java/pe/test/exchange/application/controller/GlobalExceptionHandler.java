package pe.test.exchange.application.controller;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import pe.test.exchange.application.dto.ErrorResponse;
import pe.test.exchange.domain.exception.ExchangeRateException;
import pe.test.exchange.domain.exception.InvalidConversionException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidConversionException.class)
    public ResponseEntity<ErrorResponse> handleInvalidConversion(
            InvalidConversionException exception) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
    }

    @ExceptionHandler(ExchangeRateException.class)
    public ResponseEntity<ErrorResponse> handleExchangeRate(
            ExchangeRateException exception) {

        HttpStatus status = exception.isTimeout()
                ? HttpStatus.GATEWAY_TIMEOUT
                : HttpStatus.BAD_GATEWAY;

        return buildResponse(
                status,
                exception.getMessage()
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidJson(
            HttpMessageNotReadableException exception) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "El cuerpo de la solicitud es inválido"
        );
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDatabaseError(
            DataAccessException exception) {

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "No se pudo registrar la conversión"
        );
    }

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String message) {

        ErrorResponse response = new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                message
        );

        return ResponseEntity.status(status).body(response);
    }
}