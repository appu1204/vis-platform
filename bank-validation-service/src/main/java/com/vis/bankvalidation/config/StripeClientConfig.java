package com.vis.bankvalidation.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

@Configuration
public class StripeClientConfig {

    @Bean("stripeRestClient")
    public RestClient stripeRestClient(
            @Value("${vis.stripe.base-url:https://api.stripe.com}") String stripeBaseUrl,
            @Value("${vis.stripe.secret-key:}") String stripeSecretKey) {
        return RestClient.builder()
                .baseUrl(stripeBaseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + stripeSecretKey)
                .build();
    }
}