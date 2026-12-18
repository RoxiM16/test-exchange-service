package pe.test.exchange.application.dto;

public record ErrorResponse(

        int status,
        String error,
        String message

) {
}