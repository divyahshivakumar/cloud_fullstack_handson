package com.ecommerce.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Embeddable
@Data @NoArgsConstructor @AllArgsConstructor
public class Money {
    @Column(precision = 19, scale = 4)
    private BigDecimal amount;
    private String currency;
}
