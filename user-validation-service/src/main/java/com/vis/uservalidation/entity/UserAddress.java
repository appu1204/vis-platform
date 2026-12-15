package com.vis.uservalidation.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAddress {
    
    private String city;

    private String country;

    private String line1;

    @Column(name = "postal_code", length = 20)
    private String postalCode;

    private String state;
}
