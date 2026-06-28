package com.ecommerce.service;

import com.ecommerce.domain.Catalog;
import com.ecommerce.domain.Product;
import com.ecommerce.domain.Store;
import com.ecommerce.dto.Dtos.*;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.CatalogRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.StoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CatalogService {

    private final StoreRepository storeRepo;
    private final CatalogRepository catalogRepo;
    private final ProductRepository productRepo;

    public CatalogService(StoreRepository storeRepo, CatalogRepository catalogRepo,
                          ProductRepository productRepo) {
        this.storeRepo = storeRepo;
        this.catalogRepo = catalogRepo;
        this.productRepo = productRepo;
    }

    @Transactional(readOnly = true)
    public CatalogListResponse listCatalogs(String storeId) {
        List<CatalogResponse> items = catalogRepo.findAllByStoreId(storeId)
                .stream().map(Mapper::catalog).toList();
        return new CatalogListResponse(items, items.size());
    }

    public CatalogResponse createCatalog(String storeId, CatalogCreateRequest req) {
        Store store = storeRepo.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found: " + storeId));
        Catalog catalog = Catalog.builder()
                .store(store)
                .name(req.name())
                .description(req.description())
                .entitlementGroup(req.entitlementGroup())
                .build();
        return Mapper.catalog(catalogRepo.save(catalog));
    }

    @Transactional(readOnly = true)
    public ProductListResponse listProducts(String storeId, String catalogId,
                                            String category, String brand,
                                            Boolean recommended, Boolean onSale,
                                            int page, int limit) {
        // recommended flag is resolved as onSale cross-sell/up-sell decoration on client;
        // for filtering purposes we treat it as an onSale hint here.
        Boolean saleFilter = Boolean.TRUE.equals(onSale) ? Boolean.TRUE : null;

        List<Product> all = productRepo.search(catalogId, category, brand, saleFilter);

        int from = Math.min((page - 1) * limit, all.size());
        int to   = Math.min(from + limit, all.size());
        List<ProductResponse> items = all.subList(from, to).stream()
                .map(Mapper::product).toList();
        return new ProductListResponse(items, all.size(), page, limit);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(String storeId, String catalogId, String productId) {
        Product p = productRepo.findById(productId)
                .filter(pr -> pr.getCatalog().getId().equals(catalogId))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
        return Mapper.product(p);
    }
}
