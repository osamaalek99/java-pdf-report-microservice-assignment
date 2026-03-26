package com.assignment.javaservice.client;

import java.time.Instant;

public record BackendSession(String cookieHeader, String csrfToken, Instant createdAt) {}

