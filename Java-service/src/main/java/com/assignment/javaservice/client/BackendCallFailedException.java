package com.assignment.javaservice.client;

public class BackendCallFailedException extends RuntimeException {
  private final int statusCode;

  public BackendCallFailedException(int statusCode) {
    super("Backend call failed with status " + statusCode);
    this.statusCode = statusCode;
  }

  public int statusCode() {
    return statusCode;
  }
}

