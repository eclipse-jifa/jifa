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
package org.eclipse.jifa.server.task;

import org.eclipse.jifa.server.Configuration;
import org.eclipse.jifa.server.repository.FileRepo;
import org.eclipse.jifa.server.repository.TransferringFileRepo;
import org.eclipse.jifa.server.service.FileService;
import org.eclipse.jifa.server.service.StorageService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class TestStorageRelatedTasks {

    private final LockSupport lockSupport = mock(LockSupport.class);
    private final FileRepo fileRepo = mock(FileRepo.class);
    private final TransferringFileRepo transferringFileRepo = mock(TransferringFileRepo.class);
    private final FileService fileService = mock(FileService.class);
    private final StorageService storageService = mock(StorageService.class);

    private final StorageRelatedTasks tasks = new StorageRelatedTasks(lockSupport,
                                                                      fileRepo,
                                                                      transferringFileRepo,
                                                                      fileService,
                                                                      storageService);

    @Test
    public void storageMaintenanceIsEnabledByDefault() {
        assertTrue(new Configuration().isStorageMaintenanceEnabled());
    }

    @Test
    public void disabledMaintenanceSkipsCleanup() {
        disableMaintenance();

        tasks.cleanup();

        verifyNoInteractions(lockSupport, fileRepo, transferringFileRepo, fileService, storageService);
    }

    @Test
    public void disabledMaintenanceSkipsSynchronization() throws Throwable {
        disableMaintenance();

        tasks.sync();

        verifyNoInteractions(lockSupport, fileRepo, transferringFileRepo, fileService, storageService);
    }

    @Test
    public void enabledMaintenanceChecksAvailableSpace() throws Exception {
        enableMaintenance();
        when(storageService.getAvailableSpace()).thenReturn(100L);
        when(storageService.getTotalSpace()).thenReturn(100L);

        tasks.cleanup();

        verify(storageService).getAvailableSpace();
        verify(storageService).getTotalSpace();
    }

    @Test
    public void enabledMaintenanceSynchronizesStorage() throws Throwable {
        enableMaintenance();
        when(storageService.getAllFiles()).thenReturn(Collections.emptyMap());
        doAnswer(invocation -> {
            invocation.getArgument(0, Runnable.class).run();
            return null;
        }).when(lockSupport).runUnderLockIfMaster(any(Runnable.class), eq("StorageRelatedTasks#sync"));

        tasks.sync();

        verify(storageService).getAllFiles();
    }

    private void enableMaintenance() {
        setMaintenanceEnabled(true);
    }

    private void disableMaintenance() {
        setMaintenanceEnabled(false);
    }

    private void setMaintenanceEnabled(boolean enabled) {
        Configuration configuration = new Configuration();
        configuration.setStorageMaintenanceEnabled(enabled);
        ReflectionTestUtils.setField(tasks, "config", configuration);
    }
}
