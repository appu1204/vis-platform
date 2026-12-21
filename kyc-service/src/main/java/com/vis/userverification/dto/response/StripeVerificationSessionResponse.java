
package com.vis.userverification.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StripeVerificationSessionResponse(
        String id,
        String url,
        String status,
        VerifiedOutputs verified_outputs,
        LastError last_error
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record VerifiedOutputs(
            String first_name,
            String last_name,
            Dob dob,
            Address address
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Dob(
            Integer day,
            Integer month,
            Integer year
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Address(
            String country
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record LastError(
            String code,
            String reason
    ) {}
}
