package com.ecommerce.controller;

import com.ecommerce.dto.Dtos.*;
import com.ecommerce.service.ShippingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/shipping")
@Tag(name = "Shipping", description = "Shipping rates, delivery estimates, return shipments")
public class ShippingController {

    private final ShippingService shippingService;

    public ShippingController(ShippingService shippingService) {
        this.shippingService = shippingService;
    }

    @PostMapping("/rates")
    @Operation(summary = "Calculate shipping rates")
    public ResponseEntity<ShippingRateResponse> calculateRates(@RequestBody ShippingRateRequest req) {
        return ResponseEntity.ok(shippingService.calculateRates(req));
    }

    @GetMapping("/{shipmentId}")
    @Operation(summary = "Get shipment tracking details", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ShipmentResponse> getShipment(@PathVariable String shipmentId) {
        return ResponseEntity.ok(shippingService.getShipment(shipmentId));
    }

    @PostMapping("/{shipmentId}/return")
    @Operation(summary = "Create a return shipment", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ShipmentResponse> createReturnShipment(
            @PathVariable String shipmentId,
            @RequestBody ReturnShipmentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shippingService.createReturnShipment(shipmentId, req));
    }
}
