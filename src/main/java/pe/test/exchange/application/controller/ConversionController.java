package pe.test.exchange.application.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pe.test.exchange.application.dto.ConversionRequest;
import pe.test.exchange.application.dto.ConversionResponse;
import pe.test.exchange.application.service.ConversionService;

@RestController
@RequestMapping("/api")
public class ConversionController {

    private final ConversionService conversionService;

    public ConversionController(
            ConversionService conversionService) {

        this.conversionService = conversionService;
    }

    @PostMapping("/conversion")
    public ResponseEntity<ConversionResponse> convertir(
            @RequestBody ConversionRequest request) {

        ConversionResponse response =
                conversionService.convertir(request);

        return ResponseEntity.ok(response);
    }
}