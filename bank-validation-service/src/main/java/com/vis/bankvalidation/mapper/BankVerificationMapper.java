package com.vis.bankvalidation.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import com.vis.bankvalidation.dto.response.BankVerificationResponse;
import com.vis.bankvalidation.entity.BankVerification;

@Mapper(componentModel = "spring")
public interface BankVerificationMapper {

    @Mapping(source = "id", target = "bankVerificationId")
    @Mapping(source = "providerPaymentMethodId", target = "paymentMethod")
    @Mapping(source = "routingNumber", target = "routingLast4", qualifiedByName = "last4")
    @Mapping(source = "accountNumber", target = "accountLast4", qualifiedByName = "last4")
    BankVerificationResponse toResponse(BankVerification entity);

    @Named("last4")
    default String last4(String val) {
        return (val != null && val.length() > 4) ? val.substring(val.length() - 4) : val;
    }
}