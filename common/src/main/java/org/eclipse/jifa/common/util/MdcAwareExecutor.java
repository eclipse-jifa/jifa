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

import org.slf4j.MDC;

import java.util.List;
import java.util.Map;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Decorates an executor with MDC context propagation.
 */
public final class MdcAwareExecutor {

    private MdcAwareExecutor() {
    }

    /**
     * Wrap an executor with MDC context propagation.
     *
     * @param delegate the executor to wrap
     * @return executor with MDC context propagation
     */
    public static Executor wrap(Executor delegate) {
        return command -> delegate.execute(withContext(command));
    }

    /**
     * Wrap an executor service with MDC context propagation while preserving its service API.
     *
     * @param delegate the executor service to wrap
     * @return executor service with MDC context propagation
     */
    public static ExecutorService wrap(ExecutorService delegate) {
        return new MdcAwareExecutorService(delegate);
    }

    private static Runnable withContext(Runnable command) {
        final Map<String, String> contextMap = MDC.getCopyOfContextMap();
        return () -> {
            Map<String, String> previous = MDC.getCopyOfContextMap();
            try {
                if (contextMap != null) {
                    MDC.setContextMap(contextMap);
                } else {
                    MDC.clear();
                }
                command.run();
            } finally {
                if (previous != null) {
                    MDC.setContextMap(previous);
                } else {
                    MDC.clear();
                }
            }
        };
    }

    private static final class MdcAwareExecutorService extends AbstractExecutorService {

        private final ExecutorService delegate;

        private MdcAwareExecutorService(ExecutorService delegate) {
            this.delegate = delegate;
        }

        @Override
        public void execute(Runnable command) {
            delegate.execute(withContext(command));
        }

        @Override
        public void shutdown() {
            delegate.shutdown();
        }

        @Override
        public List<Runnable> shutdownNow() {
            return delegate.shutdownNow();
        }

        @Override
        public boolean isShutdown() {
            return delegate.isShutdown();
        }

        @Override
        public boolean isTerminated() {
            return delegate.isTerminated();
        }

        @Override
        public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
            return delegate.awaitTermination(timeout, unit);
        }
    }
}
