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
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ser.std.StdSerializer;

/**
 * The acl serializer.
 *
 * @author Christian Bremer
 */
public class AclSerializer extends StdSerializer<Acl> {

  private final AclMapper<Acl> aclMapper;

  /**
   * Instantiates a new acl serializer.
   */
  public AclSerializer() {
    this(null);
  }

  /**
   * Instantiates a new acl serializer.
   *
   * @param aclMapper the acl mapper
   */
  public AclSerializer(AclMapper<Acl> aclMapper) {
    super(Acl.class);
    this.aclMapper = Objects.requireNonNullElseGet(aclMapper, DefaultAclMapper::new);
  }

  @Override
  public void serialize(Acl value, JsonGenerator gen, SerializationContext ctxt)
      throws JacksonException {

    gen.writePOJO(aclMapper.map(value));
  }
}
