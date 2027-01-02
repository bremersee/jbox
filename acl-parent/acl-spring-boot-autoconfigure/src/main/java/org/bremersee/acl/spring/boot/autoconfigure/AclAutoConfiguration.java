/*
 * Copyright 2026-2027 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.bremersee.acl.spring.boot.autoconfigure;

import java.util.HashSet;
import java.util.Set;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.bremersee.acl.Acl;
import org.bremersee.acl.mapper.AclMapper;
import org.bremersee.acl.mapper.DefaultAclMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.event.EventListener;
import org.springframework.util.ClassUtils;

/**
 * The acl autoconfiguration.
 *
 * @author Christian Bremer
 */
@ConditionalOnClass(name = {"org.bremersee.acl.mapper.DefaultAclMapper"})
@AutoConfiguration
@EnableConfigurationProperties(AclProperties.class)
public class AclAutoConfiguration {

  private static final Log log = LogFactory.getLog(AclAutoConfiguration.class);

  private final AclProperties aclProperties;

  /**
   * Instantiates a new acl autoconfiguration.
   *
   * @param aclProperties the acl properties
   */
  public AclAutoConfiguration(AclProperties aclProperties) {
    this.aclProperties = aclProperties;
  }

  /**
   * Init.
   */
  @EventListener(ApplicationReadyEvent.class)
  public void init() {
    log.info(String.format("""
            
            *********************************************************************************
            * %s
            *********************************************************************************
            * properties = %s
            *********************************************************************************""",
        ClassUtils.getUserClass(getClass()).getSimpleName(), aclProperties));
  }

  /**
   * Creates acl mapper.
   *
   * @return the acl mapper
   */
  @ConditionalOnMissingBean
  @Bean
  public AclMapper<Acl> aclMapper() {
    String[] defaultPermissions = aclProperties.getMapper().getDefaultPermissions()
        .toArray(new String[0]);
    boolean hideAdminAuthorities = aclProperties.getMapper().isHideAdminAuthorities();
    Set<String> adminAuthorities = new HashSet<>(aclProperties.getMapper().getAdminAuthorities());
    return new DefaultAclMapper(defaultPermissions, hideAdminAuthorities, adminAuthorities);
  }

}
