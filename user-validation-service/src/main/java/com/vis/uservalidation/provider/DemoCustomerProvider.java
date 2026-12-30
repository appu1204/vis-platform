package com.vis.uservalidation.provider;

import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import com.vis.uservalidation.dto.request.UserValidationRequest;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@ConditionalOnProperty(name = "vis.provider.mode", havingValue = "demo")
@RefreshScope
public class DemoCustomerProvider implements CustomerProvider{

    @Override
    public String getProviderName() {
        return "DEMO";
    }

    @Override
    public String createCustomer(UserValidationRequest request) {
        String customerId = "DEMO" + UUID.randomUUID().toString().substring(0,10);
        log.info("Demo customerId customerId={} for the externalUserId= {}", customerId, request.externalUserId());
        return customerId;
    }
}
