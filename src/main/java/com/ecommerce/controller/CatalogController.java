package com.ecommerce.controller;

import com.ecommerce.dto.Dtos.*;
import com.ecommerce.service.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/stores/{storeId}/catalogs")
@Tag(name = "Catalogs", description = "Catalog and product browsing")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    @Operation(summary = "List catalogs for a store")
    public ResponseEntity<CatalogListResponse> listCatalogs(@PathVariable String storeId) {
        return ResponseEntity.ok(catalogService.listCatalogs(storeId));
    }

    @PostMapping
    @Operation(summary = "Create a catalog", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<CatalogResponse> createCatalog(@PathVariable String storeId,
                                                          @RequestBody CatalogCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.createCatalog(storeId, req));
    }

    @GetMapping("/{catalogId}/products")
    @Operation(summary = "Browse products in a catalog")
    public ResponseEntity<ProductListResponse> listProducts(
            @PathVariable String storeId,
            @PathVariable String catalogId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String entitlement,
            @RequestParam(required = false) Boolean recommended,
            @RequestParam(required = false) Boolean onSale,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(catalogService.listProducts(
                storeId, catalogId, category, brand, recommended, onSale, page, limit));
    }

    @GetMapping("/{catalogId}/products/{productId}")
    @Operation(summary = "Get product details")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable String storeId,
                                                       @PathVariable String catalogId,
                                                       @PathVariable String productId) {
        return ResponseEntity.ok(catalogService.getProduct(storeId, catalogId, productId));
    }
}
