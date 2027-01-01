package io.github.douglasmodolo.payment_gateway.controller;

import io.github.douglasmodolo.payment_gateway.domain.charge.ChargeRequest;
import io.github.douglasmodolo.payment_gateway.domain.charge.ChargeResponse;
import io.github.douglasmodolo.payment_gateway.domain.charge.ChargeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/charges")
public class ChargeController {

    private final ChargeService service;

    public ChargeController(ChargeService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ChargeResponse> create(@RequestBody @Valid ChargeRequest request, UriComponentsBuilder uriBuilder) {
        ChargeResponse response = service.create(request);
        var uri = uriBuilder.path("/charges/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(uri).body(response);
    }
}
