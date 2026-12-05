package org.eclipse.jifa.server.domain.exception;

import com.google.gson.JsonObject;

/** Provides optional structured details for an error response. */
public interface ErrorDetailsAccessor {
    JsonObject errorDetails();
}
