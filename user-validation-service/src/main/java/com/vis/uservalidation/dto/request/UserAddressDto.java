package com.vis.uservalidation.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserAddressDto(
    
    @NotBlank
    String city,

    @NotBlank
    String country,

    @NotBlank @Size(max = 200)
    String line1,

    @NotBlank
    String postalCode,

    @NotBlank
    String state
) {}
