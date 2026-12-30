package com.vis.uservalidation.service;

import java.time.LocalDate;
import java.time.Period;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import com.vis.uservalidation.enums.ErrorCode;
import com.vis.uservalidation.exception.UserValidationException;

@Component
@RefreshScope
public class UserRuleValidator {
    private static final int MIN_AGE = 18;
    private static final int MAX_AGE = 120;

    @Value("${user.validation.allowed-countries}")
    private Set<String> allowedCountries;

    public void validate(String fullName, LocalDate dateOfBirth, String country) {

        // in this validating the user that name is in correct format
        if (!fullName.matches("^[\\p{L} .'-]+$")) {
            throw new UserValidationException(ErrorCode.VALIDATION_ERROR,"full name contains invalid characters.");
        }

        // in this check the min age criateria
        int age = Period.between(dateOfBirth, LocalDate.now()).getYears();
        if (age < MIN_AGE) {
            throw new UserValidationException(ErrorCode.UNDERAGE_APPLICANT, "user age should be at least " + MIN_AGE + " years.");
        }

        // in this check of max age criteria
        if (age > MAX_AGE) {
            throw new UserValidationException(ErrorCode.INVALID_DOB, "user age should not be more that " + MAX_AGE + " years.");
        }

        // in this check the countires allowed accept the user in the system 
        if (!allowedCountries.contains(country)) {
            throw new UserValidationException(ErrorCode.UNSUPPORTED_COUNTRY, "country " + country + " not supported in our system.");
        }

    }

}
