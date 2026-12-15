package com.vis.uservalidation.service;

import com.vis.uservalidation.dto.request.UserValidationRequest;
import com.vis.uservalidation.dto.response.UserValidationResponse;

public interface UserValidationService {

    public UserValidationResponse validateAndCreateCustomer(UserValidationRequest request);
}
