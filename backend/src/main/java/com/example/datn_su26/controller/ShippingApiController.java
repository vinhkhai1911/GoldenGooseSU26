package com.example.datn_su26.controller;
import com.example.datn_su26.dto.ShippingCalculationRequest;
import com.example.datn_su26.dto.ShippingCalculationResponse;
import com.example.datn_su26.service.ShippingCalculationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/api/shipping")
public class ShippingApiController {
    private final ShippingCalculationService shippingCalculationService;
    public ShippingApiController(ShippingCalculationService shippingCalculationService) { this.shippingCalculationService = shippingCalculationService; }
    @PostMapping("/calculate")
    public ResponseEntity<ShippingCalculationResponse> calculate(@RequestBody ShippingCalculationRequest request) {
        return ResponseEntity.ok(shippingCalculationService.calculate(request));
    }
}
