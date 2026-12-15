package com.vis.uservalidation.dto.request;

import java.time.LocalDate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserValidationRequest(

    @NotNull @Size(max = 64)
    String externalUserId,

    @NotBlank @Size(min = 2, max = 256)
    String fullName,

    @NotBlank @Email @Size(max = 200)
    String email,

    @NotBlank @Size(max = 20)
    @Pattern(regexp = "^\\+[1-9]\\d{7,14}$",
        message = "Phone number must be in E.164 format (e.g. +919876543210)")
    String phone,

    @NotNull @Past
    LocalDate dateOfBirth,

    @NotNull @Valid
    UserAddressDto address
) {}
