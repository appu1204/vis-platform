package com.vis.bankvalidation.provider;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import com.vis.bankvalidation.dto.request.BankVerificationRequest;
import com.vis.bankvalidation.dto.response.BankVerificationProviderResponse;
import com.vis.bankvalidation.dto.response.StripeSetupIntentResponse;
import com.vis.bankvalidation.enums.BankErrorCode;
import com.vis.bankvalidation.exception.BankVerificationException;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

@Component
@ConditionalOnProperty(name = "vis.bank.provider", havingValue = "stripe")
public class StripeBankVerificationProvider implements BankVerificationProvider{
    private final RestClient stripeRestClient;

    public StripeBankVerificationProvider(@Qualifier("stripeRestClient") RestClient stripeRestClient) {
        this.stripeRestClient = stripeRestClient;
    }

    @Override
    public String getProviderName() {
        return "STRIPE";
    }

    @Override
    @CircuitBreaker(name = "bankvalidation-service", fallbackMethod = "fallbackProcessBank")
    @Retry(name = "bankvalidation-service")
    public BankVerificationProviderResponse createSetupIntent(BankVerificationRequest request) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("customer", request.stripeCustomerId());
        form.add("allowed_payment_method_types[]", "us_bank_account");
        form.add("payment_method_data[type]", "us_bank_account");
        form.add("payment_method_data[us_bank_account][routing_number]", request.routingNumber());
        form.add("payment_method_data[us_bank_account][account_number]", request.accountNumber());
        form.add("payment_method_data[us_bank_account][account_holder_type]", request.accountHolderType());
        form.add("payment_method_data[billing_details][name]", request.accountHolderName());
        form.add("payment_method_data[billing_details][email]", request.email());
        form.add("mandate_data[customer_acceptance][type]", "online");
        form.add("mandate_data[customer_acceptance][online][ip_address]",
                hasText(request.clientIp()) ? request.clientIp() : "127.0.0.1");
        form.add("mandate_data[customer_acceptance][online][user_agent]",
                hasText(request.userAgent()) ? request.userAgent() : "VIS-BankValidation/1.0");
        form.add("confirm", "true");

        try {
            StripeSetupIntentResponse resp = stripeRestClient.post()
                    .uri("/v1/setup_intents")
                    .header("Idempotency-Key", request.caseId() + "-bank")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(StripeSetupIntentResponse.class);

            return new BankVerificationProviderResponse(
                    resp.id(),
                    resp.paymentMethod(),
                    resp.status()
            );
        } catch (HttpClientErrorException ex) {
            throw new BankVerificationException(BankErrorCode.INVALID_REQUEST, "Stripe rejected bank verification: " + ex.getResponseBodyAsString(), ex);
        }
    }

    public BankVerificationProviderResponse fallbackProcessBank(BankVerificationRequest request, Throwable ex) {
        if (ex instanceof BankVerificationException bve) {
            throw bve;
        }
        throw new BankVerificationException(BankErrorCode.PROVIDER_UNAVAILABLE, "Stripe bank service is currently unavailable", ex);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
