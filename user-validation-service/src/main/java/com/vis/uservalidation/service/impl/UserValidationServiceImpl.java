package com.vis.uservalidation.service.impl;

// import com.vis.uservalidation.repository.BlockedUserRepository;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vis.uservalidation.dto.request.UserAddressDto;
import com.vis.uservalidation.dto.request.UserValidationRequest;
import com.vis.uservalidation.dto.response.UserValidationResponse;
import com.vis.uservalidation.entity.ValidatedUser;
import com.vis.uservalidation.enums.ErrorCode;
import com.vis.uservalidation.exception.UserValidationException;
import com.vis.uservalidation.mapper.UserValidationMapper;
import com.vis.uservalidation.provider.CustomerProvider;
import com.vis.uservalidation.repository.ValidatedUserRepository;
import com.vis.uservalidation.service.UserRuleValidator;
import com.vis.uservalidation.service.UserValidationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserValidationServiceImpl implements UserValidationService{

    // private final BlockedUserRepository blockedUserRepository;
    private final ValidatedUserRepository validatedUserRepository;
    private final UserValidationMapper userValidationMapper;
    private final UserRuleValidator userRuleValidator;
    private final CustomerProvider customerProvider;
    
    @Override
    @Transactional
    public UserValidationResponse validateAndCreateCustomer(UserValidationRequest request) {

        /** 
         * 1. User Request Coming from the client side so normalize the request so that data can be validate
         * is user data is coming in irregular format so first normalized it to next validation process
        */
        UserValidationRequest normalizedRequest = normalizedRequest(request);
        String externalUserId = normalizedRequest.externalUserId();
        String email = normalizedRequest.email();
        String phone = normalizedRequest.phone();
        
        /**
         * 2. Validation check 2 
         * in this validating the user with externalUserId that same user is trying to create
         * new StripeCustomerId -> DUPLICATE_CHECK
         */
        Optional<ValidatedUser> existingUser = validatedUserRepository.findByExternalUserId(externalUserId);
        if (existingUser.isPresent()) {
            ValidatedUser existing = existingUser.get();
            if (!existing.getEmail().equals(email)) {
                throw new UserValidationException(ErrorCode.DUPLICATE_USER,
                    "externalUserId is already registered with a different email");
            }
            log.info("Returning existing validated user externalUserId = {}", externalUserId);
            return userValidationMapper.toResponse(existing);
        }

        /**
         * 3. Validation check -> BLOCKLIST_CHECK
         * in this we need to check that user is blocklisted and again try to create account in
         * our system
         */
        

        /**
         * 4. Validation check -> Rules (age >= 18, allowed Country, name Format)
         * in this validation check we need to check the user is eligible by the requirement of the
         * provider given like age, country that provider allowed to add in the system
         */
        userRuleValidator.validate(
            normalizedRequest.fullName(),
            normalizedRequest.dateOfBirth(),
            normalizedRequest.address().country()
        );

        /**
         * 5. Validation check -> Duplicate Email check 
         * user is trying to create the account but email already registerd in system
         * and providing different externalUserId
         */
        if(validatedUserRepository.existsByEmailOrPhone(email, phone)) {
            throw new UserValidationException(ErrorCode.DUPLICATE_USER, "user exsists by this email or phone");
        }

        /**
         * After these validation completed
         * User Data will be sent to the External provider -> ex(Stripe POST v1/customers) to create the 
         * customer account in the system 
         */
        String stripeCustomerId = customerProvider.createCustomer(normalizedRequest);

        /**
         * when customer is created in the system now 
         * need to save in the db
         */
        ValidatedUser entity = userValidationMapper.toEntity(normalizedRequest, stripeCustomerId, customerProvider.getProviderName());
        ValidatedUser saved = validatedUserRepository.save(entity);
        return userValidationMapper.toResponse(saved);

    }

    private UserValidationRequest normalizedRequest(UserValidationRequest request) {
        UserAddressDto address = request.address();
        return new UserValidationRequest(
            request.externalUserId().trim(),
            request.fullName().trim().replaceAll("\\s+", " "),
            request.email().trim().toLowerCase(),
            request.phone().trim(),
            request.dateOfBirth(),
            new UserAddressDto(
                address.city().trim(),
                address.country().trim().toUpperCase(),
                address.line1().trim(),
                address.postalCode().trim(),
                address.state().trim())
            );
    }
}
