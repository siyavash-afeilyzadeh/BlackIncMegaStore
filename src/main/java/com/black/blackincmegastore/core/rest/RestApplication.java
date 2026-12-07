package com.black.blackincmegastore.core.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Registers the JAX-RS application and sets {@code /api/v1} as its base path.
 */
@ApplicationPath("/api/v1")
public class RestApplication extends Application {
}
