package com.vis.uservalidation.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.vis.uservalidation.dto.request.UserAddressDto;
import com.vis.uservalidation.dto.request.UserValidationRequest;
import com.vis.uservalidation.dto.response.UserValidationResponse;
import com.vis.uservalidation.entity.UserAddress;
import com.vis.uservalidation.entity.ValidatedUser;

@Mapper(componentModel = "spring")
public interface UserValidationMapper {

    // Entity to Response DTO
    @Mapping(target = "userId", source = "id")
    @Mapping(target = "validatedAt", source = "createdAt")
    UserValidationResponse toResponse(ValidatedUser entity);

    // Request DTo to Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "stripeCustomerId", source = "stripeCustomerId")
    @Mapping(target = "provider", source = "provider")
    @Mapping(target = "validationStatus", constant = "VALIDATED")
    @Mapping(target = "rejectionReason", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    ValidatedUser toEntity(UserValidationRequest request, String stripeCustomerId, String provider);

    UserAddress toUserAddress(UserAddressDto dto);
    UserAddressDto toAddressDto(UserAddress address);
}
