package com.vis.uservalidation.provider;

import com.vis.uservalidation.dto.request.UserValidationRequest;

public interface CustomerProvider {
    String getProviderName();
    String createCustomer(UserValidationRequest request);
}
