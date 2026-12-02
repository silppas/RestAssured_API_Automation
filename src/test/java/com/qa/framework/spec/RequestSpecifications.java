package com.qa.framework.spec;

import com.qa.framework.config.FrameworkConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.specification.RequestSpecification;

public final class RequestSpecifications {

    private RequestSpecifications() {
    }

    public static RequestSpecification json() {
        int connectTimeoutMs = FrameworkConfig.connectTimeoutMs();
        int readTimeoutMs = FrameworkConfig.readTimeoutMs();

        RestAssuredConfig config = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", connectTimeoutMs)
                        .setParam("http.socket.timeout", readTimeoutMs));

        return new RequestSpecBuilder()
                .setBaseUri(FrameworkConfig.baseUri())
                .setAccept("application/json")
                .setContentType("application/json")
                .setConfig(config)
                .build();
    }
}
