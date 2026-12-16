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

import org.eclipse.jifa.server.component.CurrentStaticWorker;
import org.eclipse.jifa.server.repository.DeletedFileRepo;
import org.eclipse.jifa.server.repository.ExternalLoginDataRepo;
import org.eclipse.jifa.server.repository.FileRepo;
import org.eclipse.jifa.server.repository.FileStaticWorkerBindRepo;
import org.eclipse.jifa.server.repository.LoginDataRepo;
import org.eclipse.jifa.server.repository.TransferringFileRepo;
import org.eclipse.jifa.server.repository.UserRepo;
import org.eclipse.jifa.server.service.CipherService;
import org.eclipse.jifa.server.service.FileService;
import org.eclipse.jifa.server.service.JwtService;
import org.eclipse.jifa.server.service.StorageService;
import org.eclipse.jifa.server.service.UserService;
import org.eclipse.jifa.server.service.WorkerService;
import org.eclipse.jifa.server.service.impl.FileServiceImpl;
import org.eclipse.jifa.server.service.impl.StorageServiceImpl;
import org.eclipse.jifa.server.service.impl.UserServiceImpl;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

@AutoConfiguration
public class JifaServiceAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(StorageService.class)
    public StorageServiceImpl storageService(CipherService cipherService) {
        return new StorageServiceImpl(cipherService);
    }

    @Bean
    @ConditionalOnMissingBean(FileService.class)
    public FileServiceImpl fileService(TransactionTemplate transactionTemplate,
                                       UserService userService,
                                       FileRepo fileRepo,
                                       TransferringFileRepo transferringFileRepo,
                                       DeletedFileRepo deletedFileRepo,
                                       ObjectProvider<CurrentStaticWorker> currentStaticWorker,
                                       ObjectProvider<FileStaticWorkerBindRepo> fileStaticWorkerBindRepo,
                                       ObjectProvider<StorageService> storageService,
                                       ObjectProvider<WorkerService> workerService,
                                       TaskScheduler taskScheduler) {
        return new FileServiceImpl(transactionTemplate,
                                   userService,
                                   fileRepo,
                                   transferringFileRepo,
                                   deletedFileRepo,
                                   currentStaticWorker.getIfAvailable(),
                                   fileStaticWorkerBindRepo.getIfAvailable(),
                                   storageService.getIfAvailable(),
                                   workerService.getIfAvailable(),
                                   taskScheduler);
    }

    @Bean
    @ConditionalOnMissingBean(UserService.class)
    public UserServiceImpl userService(TransactionTemplate transactionTemplate,
                                       UserRepo userRepo,
                                       LoginDataRepo loginDataRepo,
                                       ExternalLoginDataRepo externalLoginDataRepo,
                                       CipherService cipherService,
                                       PasswordEncoder encoder,
                                       JwtService jwtService) {
        return new UserServiceImpl(transactionTemplate,
                                   userRepo,
                                   loginDataRepo,
                                   externalLoginDataRepo,
                                   cipherService,
                                   encoder,
                                   jwtService);
    }
}
