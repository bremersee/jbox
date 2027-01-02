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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.bremersee.acl.Acl;
import org.bremersee.acl.mapper.AclMapper;
import org.bremersee.acl.mapper.DefaultAclMapper;
import org.bremersee.acl.mapper.jackson.AclModule;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.event.EventListener;
import org.springframework.util.ClassUtils;
import tools.jackson.databind.json.JsonMapper.Builder;

/**
 * The acl jackson json mapper builder customizer.
 *
 * @author Christian Bremer
 */
@ConditionalOnWebApplication
@ConditionalOnClass(name = {
    "org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer",
    "org.bremersee.acl.mapper.jackson.AclModule",
    "tools.jackson.databind.json.JsonMapper"})
@AutoConfiguration
@AutoConfigureAfter(AclAutoConfiguration.class)
public class AclJacksonJsonMapperBuilderCustomizer
    implements JsonMapperBuilderCustomizer {

  private static final Log log = LogFactory.getLog(AclJacksonJsonMapperBuilderCustomizer.class);

  private final AclMapper<Acl> aclMapper;

  /**
   * Instantiates a new acl jackson json mapper builder customizer.
   *
   * @param aclMapperProvider the acl mapper provider
   */
  public AclJacksonJsonMapperBuilderCustomizer(ObjectProvider<AclMapper<Acl>> aclMapperProvider) {
    this.aclMapper = aclMapperProvider.getIfAvailable(DefaultAclMapper::new);
  }

  /**
   * Init.
   */
  @EventListener(ApplicationReadyEvent.class)
  public void init() {
    log.info(String.format("""
            
            *********************************************************************************
            * %s
            *********************************************************************************""",
        ClassUtils.getUserClass(getClass()).getSimpleName()));
  }

  @Override
  public void customize(Builder jsonMapperBuilder) {
    jsonMapperBuilder.addModule(new AclModule(aclMapper));
  }
}
