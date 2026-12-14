/********************************************************************************
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information regarding copyright ownership.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 ********************************************************************************/
package org.eclipse.jifa.server.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.eclipse.jifa.server.Constant;
import org.eclipse.jifa.server.domain.exception.ErrorDetailsAccessor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class TestErrorUtil {
    private static class ErrorWithDetails extends RuntimeException implements ErrorDetailsAccessor {
        @Override
        public JsonObject errorDetails() {
            JsonObject details = new JsonObject();
            details.addProperty("example", "value");
            return details;
        }
    }

    @Test
    public void ordinaryErrorsHaveNoDetails() {
        JsonObject body = json(new IllegalArgumentException("bad input"));
        assertFalse(body.has("details"));
        assertEquals("ILLEGAL_ARGUMENT", body.get("errorCode").getAsString());
    }

    @Test
    public void wrappedErrorsCarryTheirDetails() {
        JsonObject body = json(new RuntimeException(new ErrorWithDetails()));
        assertEquals("value", body.getAsJsonObject("details").get("example").getAsString());
    }

    private static JsonObject json(Throwable error) {
        return JsonParser.parseString(new String(ErrorUtil.toJson(error), Constant.CHARSET)).getAsJsonObject();
    }
}
