package com.ecommerce.controller;

import com.ecommerce.dto.Dtos.*;
import com.ecommerce.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/stores")
@Tag(name = "Stores", description = "Store creation and store policy management")
public class StoreController {

    private final StoreService storeService;

    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping
    @Operation(summary = "List all stores")
    public ResponseEntity<StoreListResponse> listStores(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(storeService.listStores(page, limit));
    }

    @PostMapping
    @Operation(summary = "Create a new store", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<StoreResponse> createStore(@RequestBody StoreCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(storeService.createStore(req));
    }

    @GetMapping("/{storeId}")
    @Operation(summary = "Get store details")
    public ResponseEntity<StoreResponse> getStore(@PathVariable String storeId) {
        return ResponseEntity.ok(storeService.getStore(storeId));
    }

    @GetMapping("/{storeId}/policies")
    @Operation(summary = "Get store policies")
    public ResponseEntity<StorePolicyDto> getPolicies(@PathVariable String storeId) {
        return ResponseEntity.ok(storeService.getPolicies(storeId));
    }

    @PutMapping("/{storeId}/policies")
    @Operation(summary = "Create or replace store policies", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<StorePolicyDto> upsertPolicies(@PathVariable String storeId,
                                                          @RequestBody StorePolicyDto dto) {
        return ResponseEntity.ok(storeService.upsertPolicies(storeId, dto));
    }
}
