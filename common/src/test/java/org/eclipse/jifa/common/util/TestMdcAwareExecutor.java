/********************************************************************************
 * Copyright (c) 2025 Contributors to the Eclipse Foundation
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
package org.eclipse.jifa.common.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestMdcAwareExecutor {

    @BeforeEach
    public void setup() {
        MDC.clear();
    }

    @AfterEach
    public void cleanup() {
        MDC.clear();
    }

    @Test
    public void testMdcPropagationAcrossExecutor() throws InterruptedException {
        String expectedRequestId = "test-request-123";
        MDC.put("requestId", expectedRequestId);

        Executor mdcAwareExecutor = MdcAwareExecutor.wrap(Runnable::run);
        AtomicReference<String> capturedRequestId = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        mdcAwareExecutor.execute(() -> {
            capturedRequestId.set(MDC.get("requestId"));
            latch.countDown();
        });

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals(expectedRequestId, capturedRequestId.get());
    }

    @Test
    public void testMdcPropagationWithExecutorService() throws Exception {
        ExecutorService plainExecutor = (ExecutorService) ExecutorFactory.newExecutor("TestMDC", 2, 10);
        ExecutorService mdcAwareExecutor = MdcAwareExecutor.wrap(plainExecutor);

        MDC.put("requestId", "thread-pool-test-456");
        MDC.put("userId", "test-user");

        AtomicReference<String> capturedRequestId = new AtomicReference<>();
        AtomicReference<String> capturedUserId = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        mdcAwareExecutor.execute(() -> {
            capturedRequestId.set(MDC.get("requestId"));
            capturedUserId.set(MDC.get("userId"));
            latch.countDown();
        });

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals("thread-pool-test-456", capturedRequestId.get());
        assertEquals("test-user", capturedUserId.get());
    }

    @Test
    public void testMdcClearedWhenNull() throws InterruptedException {
        var contextMap = MDC.getCopyOfContextMap();
        assertTrue(contextMap == null || contextMap.isEmpty());

        Executor mdcAwareExecutor = MdcAwareExecutor.wrap(Runnable::run);
        AtomicReference<String> capturedRequestId = new AtomicReference<>("not-null");
        CountDownLatch latch = new CountDownLatch(1);

        mdcAwareExecutor.execute(() -> {
            capturedRequestId.set(MDC.get("requestId"));
            latch.countDown();
        });

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertNull(capturedRequestId.get());
    }

    @Test
    public void testMdcRestoresAfterExecution() throws InterruptedException {
        Executor mdcAwareExecutor = MdcAwareExecutor.wrap(Runnable::run);
        String parentRequestId = "parent-request-789";
        MDC.put("requestId", parentRequestId);

        CountDownLatch latch = new CountDownLatch(1);
        mdcAwareExecutor.execute(() -> {
            assertEquals(parentRequestId, MDC.get("requestId"));
            MDC.put("requestId", "modified-in-task");
            MDC.put("taskSpecific", "task-value");
            latch.countDown();
        });

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals(parentRequestId, MDC.get("requestId"));
        assertNull(MDC.get("taskSpecific"));
    }

    @Test
    public void testMdcPropagationThroughCompletableFuture() throws Exception {
        String expectedRequestId = "async-future-test-999";
        MDC.put("requestId", expectedRequestId);
        Executor mdcAwareExecutor = MdcAwareExecutor.wrap(ExecutorFactory.newExecutor("TestAsync"));

        AtomicReference<String> capturedInFirstStage = new AtomicReference<>();
        AtomicReference<String> capturedInSecondStage = new AtomicReference<>();
        CompletableFuture<String> future = CompletableFuture
                .supplyAsync(() -> {
                    capturedInFirstStage.set(MDC.get("requestId"));
                    return "first";
                }, mdcAwareExecutor)
                .thenApplyAsync(result -> {
                    capturedInSecondStage.set(MDC.get("requestId"));
                    return result + "-second";
                }, mdcAwareExecutor);

        future.get(5, TimeUnit.SECONDS);
        assertEquals(expectedRequestId, capturedInFirstStage.get());
        assertEquals(expectedRequestId, capturedInSecondStage.get());
    }

    @Test
    public void testMultipleContextValues() throws InterruptedException {
        MDC.put("requestId", "req-123");
        MDC.put("userId", "user-456");
        MDC.put("sessionId", "session-789");
        MDC.put("correlationId", "corr-abc");

        Executor mdcAwareExecutor = MdcAwareExecutor.wrap(ExecutorFactory.newExecutor("TestMulti"));
        AtomicReference<String> reqId = new AtomicReference<>();
        AtomicReference<String> userId = new AtomicReference<>();
        AtomicReference<String> sessionId = new AtomicReference<>();
        AtomicReference<String> corrId = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        mdcAwareExecutor.execute(() -> {
            reqId.set(MDC.get("requestId"));
            userId.set(MDC.get("userId"));
            sessionId.set(MDC.get("sessionId"));
            corrId.set(MDC.get("correlationId"));
            latch.countDown();
        });

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals("req-123", reqId.get());
        assertEquals("user-456", userId.get());
        assertEquals("session-789", sessionId.get());
        assertEquals("corr-abc", corrId.get());
    }
}
