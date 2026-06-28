package com.ecommerce.domain;

import jakarta.persistence.*;
import lombok.*;

@Embeddable
@Data @NoArgsConstructor @AllArgsConstructor
public class Address {
    private String line1;
    private String line2;
    private String city;
    private String state;
    @Column(name = "postal_code")
    private String postalCode;
    private String country;
}
