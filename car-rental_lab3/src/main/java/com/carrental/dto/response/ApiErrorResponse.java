package com.carrental.dto.response;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(int status, String error, String message, String path,
                               Instant timestamp, List<FieldErrorDetail> fieldErrors) {
    public record FieldErrorDetail(String field, String message) {
    }
}
