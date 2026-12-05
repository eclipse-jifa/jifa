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
package org.eclipse.jifa.autoconfigure;

import org.eclipse.jifa.server.Configuration;
import org.eclipse.jifa.server.enums.Role;
import org.eclipse.jifa.server.repository.DeletedFileRepo;
import org.eclipse.jifa.server.repository.ExternalLoginDataRepo;
import org.eclipse.jifa.server.repository.FileRepo;
import org.eclipse.jifa.server.repository.LoginDataRepo;
import org.eclipse.jifa.server.repository.TransferringFileRepo;
import org.eclipse.jifa.server.repository.UserRepo;
import org.eclipse.jifa.server.service.CipherService;
import org.eclipse.jifa.server.service.FileService;
import org.eclipse.jifa.server.service.JwtService;
import org.eclipse.jifa.server.service.StorageService;
import org.eclipse.jifa.server.service.UserService;
import org.eclipse.jifa.server.service.impl.FileServiceImpl;
import org.eclipse.jifa.server.service.impl.StorageServiceImpl;
import org.eclipse.jifa.server.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

public class TestJifaServiceAutoConfiguration {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(JifaServiceAutoConfiguration.class))
            .withBean(Configuration.class, TestJifaServiceAutoConfiguration::configuration)
            .withBean(TransactionTemplate.class, () -> mock(TransactionTemplate.class))
            .withBean(UserRepo.class, () -> mock(UserRepo.class))
            .withBean(LoginDataRepo.class, () -> mock(LoginDataRepo.class))
            .withBean(ExternalLoginDataRepo.class, () -> mock(ExternalLoginDataRepo.class))
            .withBean(CipherService.class, () -> mock(CipherService.class))
            .withBean(PasswordEncoder.class, () -> mock(PasswordEncoder.class))
            .withBean(JwtService.class, () -> mock(JwtService.class))
            .withBean(FileRepo.class, () -> mock(FileRepo.class))
            .withBean(TransferringFileRepo.class, () -> mock(TransferringFileRepo.class))
            .withBean(DeletedFileRepo.class, () -> mock(DeletedFileRepo.class))
            .withBean(TaskScheduler.class, () -> mock(TaskScheduler.class));

    @Test
    public void createsTheDefaultStorageService() {
        runner.run(context -> {
            assertThat(context).hasSingleBean(StorageService.class);
            assertThat(context).hasSingleBean(StorageServiceImpl.class);
        });
    }

    @Test
    public void createsTheDefaultFileService() {
        runner.run(context -> {
            assertThat(context).hasSingleBean(FileService.class);
            assertThat(context).hasSingleBean(FileServiceImpl.class);
        });
    }

    @Test
    public void createsTheDefaultUserService() {
        runner.run(context -> {
            assertThat(context).hasSingleBean(UserService.class);
            assertThat(context).hasSingleBean(UserServiceImpl.class);
        });
    }

    @Test
    public void keepsAnExistingStorageService() {
        StorageService replacement = mock(StorageService.class);
        runner.withBean(StorageService.class, () -> replacement)
              .run(context -> {
                  assertThat(context).hasSingleBean(StorageService.class);
                  assertThat(context).doesNotHaveBean(StorageServiceImpl.class);
                  assertThat(context.getBean(StorageService.class)).isSameAs(replacement);
              });
    }

    @Test
    public void keepsAnExistingFileService() {
        FileService replacement = mock(FileService.class);
        runner.withBean(FileService.class, () -> replacement)
              .run(context -> {
                  assertThat(context).hasSingleBean(FileService.class);
                  assertThat(context).doesNotHaveBean(FileServiceImpl.class);
                  assertThat(context.getBean(FileService.class)).isSameAs(replacement);
              });
    }

    @Test
    public void keepsAnExistingUserService() {
        UserService replacement = mock(UserService.class);
        runner.withBean(UserService.class, () -> replacement)
              .run(context -> {
                  assertThat(context).hasSingleBean(UserService.class);
                  assertThat(context).doesNotHaveBean(UserServiceImpl.class);
                  assertThat(context.getBean(UserService.class)).isSameAs(replacement);
              });
    }

    private static Configuration configuration() {
        Configuration configuration = new Configuration();
        configuration.setRole(Role.MASTER);
        configuration.setAdminUsername(null);
        return configuration;
    }
}
