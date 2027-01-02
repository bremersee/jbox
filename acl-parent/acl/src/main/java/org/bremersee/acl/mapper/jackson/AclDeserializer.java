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

package org.bremersee.acl.mapper.jackson;

import java.util.Objects;
import org.bremersee.acl.Acl;
import org.bremersee.acl.mapper.AclMapper;
import org.bremersee.acl.mapper.DefaultAclMapper;
import org.bremersee.acl.model.AccessControlList;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

/**
 * The acl deserializer.
 *
 * @author Christian Bremer
 */
public class AclDeserializer extends StdDeserializer<Acl> {

  private final AclMapper<Acl> aclMapper;

  /**
   * Instantiates a new acl deserializer.
   */
  public AclDeserializer() {
    this(null);
  }

  /**
   * Instantiates a new acl deserializer.
   *
   * @param aclMapper the acl mapper
   */
  public AclDeserializer(AclMapper<Acl> aclMapper) {
    super(Acl.class);
    this.aclMapper = Objects.requireNonNullElseGet(aclMapper, DefaultAclMapper::new);
  }

  @Override
  public Acl deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
    AccessControlList accessControlList = p.readValueAs(AccessControlList.class);
    return aclMapper.map(accessControlList);
  }
}
