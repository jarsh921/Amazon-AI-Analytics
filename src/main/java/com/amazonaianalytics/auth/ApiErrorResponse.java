package com.amazonaianalytics.auth;

public record ApiErrorResponse(
    int errorCode,
    String description) {

}
