package com.ijsolutions.Customer_Service.model

import groovy.transform.EqualsAndHashCode
import groovy.transform.ToString
import jakarta.validation.constraints.NotNull

@EqualsAndHashCode
@ToString
class CustomerRequest {
    String firstName
    String lastName

    @NotNull
    Long contactNumber
}
