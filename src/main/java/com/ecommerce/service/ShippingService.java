package com.ecommerce.service;

import com.ecommerce.domain.*;
import com.ecommerce.dto.Dtos.*;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ShipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ShippingService {

    private final ShipmentRepository shipmentRepo;
    private final OrderRepository orderRepo;

    public ShippingService(ShipmentRepository shipmentRepo, OrderRepository orderRepo) {
        this.shipmentRepo = shipmentRepo;
        this.orderRepo = orderRepo;
    }

    public ShippingRateResponse calculateRates(ShippingRateRequest req) {
        // Stub carriers
        List<ShippingRateDto> rates = List.of(
                new ShippingRateDto("rate-std",    "UPS",   "Standard",  new MoneyDto(new BigDecimal("5.99"),  "USD"), 5),
                new ShippingRateDto("rate-exp",    "UPS",   "Express",   new MoneyDto(new BigDecimal("14.99"), "USD"), 2),
                new ShippingRateDto("rate-over",   "FedEx", "Overnight", new MoneyDto(new BigDecimal("29.99"), "USD"), 1)
        );
        return new ShippingRateResponse(rates);
    }

    @Transactional(readOnly = true)
    public ShipmentResponse getShipment(String shipmentId) {
        return shipmentRepo.findById(shipmentId)
                .map(Mapper::shipment)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found: " + shipmentId));
    }

    public ShipmentResponse createReturnShipment(String shipmentId, ReturnShipmentRequest req) {
        Shipment original = shipmentRepo.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found: " + shipmentId));

        Shipment returnShipment = Shipment.builder()
                .orderId(original.getOrderId())
                .carrier(original.getCarrier())
                .trackingNumber("RET-" + System.currentTimeMillis())
                .status(ShipmentStatus.PENDING)
                .estimatedDelivery(LocalDate.now().plusDays(7))
                .isReturn(true)
                .build();

        // Update order status
        orderRepo.findById(original.getOrderId()).ifPresent(o -> {
            o.setStatus(OrderStatus.RETURNED);
            orderRepo.save(o);
        });

        return Mapper.shipment(shipmentRepo.save(returnShipment));
    }
}
