package com.qa.framework.spec;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;

public final class ResponseSpecifications {

    private ResponseSpecifications() {
    }

    public static ResponseSpecification json() {
        return new ResponseSpecBuilder()
                .expectContentType("application/json")
                .build();
    }
}
