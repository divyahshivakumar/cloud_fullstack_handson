package com.ecommerce.service;

import com.ecommerce.domain.Store;
import com.ecommerce.domain.StorePolicy;
import com.ecommerce.dto.Dtos.*;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.StorePolicyRepository;
import com.ecommerce.repository.StoreRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StoreService {

    private final StoreRepository storeRepo;
    private final StorePolicyRepository policyRepo;

    public StoreService(StoreRepository storeRepo, StorePolicyRepository policyRepo) {
        this.storeRepo = storeRepo;
        this.policyRepo = policyRepo;
    }

    @Transactional(readOnly = true)
    public StoreListResponse listStores(int page, int limit) {
        var paged = storeRepo.findAll(PageRequest.of(page - 1, limit));
        List<StoreResponse> items = paged.getContent().stream().map(Mapper::store).toList();
        return new StoreListResponse(items, paged.getTotalElements(), page, limit);
    }

    public StoreResponse createStore(StoreCreateRequest req) {
        Store store = Store.builder()
                .name(req.name())
                .description(req.description())
                .currency(req.currency() != null ? req.currency() : "USD")
                .build();
        return Mapper.store(storeRepo.save(store));
    }

    @Transactional(readOnly = true)
    public StoreResponse getStore(String storeId) {
        return Mapper.store(findOrThrow(storeId));
    }

    @Transactional(readOnly = true)
    public StorePolicyDto getPolicies(String storeId) {
        findOrThrow(storeId);
        return policyRepo.findByStoreId(storeId)
                .map(Mapper::policy)
                .orElse(new StorePolicyDto(null, null, null, null));
    }

    public StorePolicyDto upsertPolicies(String storeId, StorePolicyDto dto) {
        Store store = findOrThrow(storeId);
        StorePolicy policy = policyRepo.findByStoreId(storeId)
                .orElse(StorePolicy.builder().store(store).build());
        policy.setReturnWindowDays(dto.returnWindowDays());
        policy.setAllowGuestCheckout(dto.allowGuestCheckout());
        policy.setTaxIncluded(dto.taxIncluded());
        policy.setShippingPolicy(dto.shippingPolicy());
        return Mapper.policy(policyRepo.save(policy));
    }

    private Store findOrThrow(String id) {
        return storeRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found: " + id));
    }
}
