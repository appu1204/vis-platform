package com.vis.userverification.mapper;

import com.vis.userverification.dto.request.KycSessionRequest;
import com.vis.userverification.dto.response.KycSessionProviderResponse;
import com.vis.userverification.dto.response.KycSessionResponse;
import com.vis.userverification.dto.response.KycVerificationStatusResponse;
import com.vis.userverification.entity.KycSession;
import com.vis.userverification.entity.KycStatusHistory;
import com.vis.userverification.enums.KycStatus;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface KycSessionMapper {

    // 1. Request + Provider Result -> KycSession Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "verifiedFirstName", ignore = true)
    @Mapping(target = "verifiedLastName", ignore = true)
    @Mapping(target = "verifiedDob", ignore = true)
    @Mapping(target = "verifiedCountry", ignore = true)
    @Mapping(target = "failureCode", expression = "java(null)")
    @Mapping(target = "failureReason", expression = "java(null)")
    @Mapping(target = "caseId", source = "request.caseId")
    @Mapping(target = "externalUserId", source = "request.externalUserId")
    @Mapping(target = "stripeCustomerId", source = "request.stripeCustomerId")
    @Mapping(target = "email", source = "request.email")
    @Mapping(target = "verificationType", source = "request.verificationType")
    @Mapping(target = "provider", source = "providerName")
    @Mapping(target = "providerSessionId", source = "result.providerSessionId")
    @Mapping(target = "kycUrl", source = "result.kycUrl")
    @Mapping(target = "status", source = "result.status")
    @Mapping(target = "attemptCount", source = "attempt")
    void updateEntity(
            @MappingTarget KycSession session,
            KycSessionRequest request,
            KycSessionProviderResponse result,
            String providerName,
            int attempt
    );

    // 2. Map KycSession Entity -> KycSessionResponse DTO
    @Mapping(target = "kycSessionId", source = "id")
    KycSessionResponse toResponse(KycSession session);

    // to saveHistory
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "caseId", source = "session.caseId")
    @Mapping(target = "providerSessionId", source = "session.providerSessionId")
    @Mapping(target = "fromStatus", source = "fromStatus")
    @Mapping(target = "toStatus", source = "session.status")
    @Mapping(target = "eventNote", source = "note")
    KycStatusHistory toHistory(KycSession session, KycStatus fromStatus, String note);

    // get the update of the status -> response 
    @Mapping(target = "kycSessionId", source = "id")
    KycVerificationStatusResponse toStatusResponse(KycSession session);
}
