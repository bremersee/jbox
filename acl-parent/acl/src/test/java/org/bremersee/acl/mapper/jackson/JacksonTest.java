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

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;
import org.bremersee.acl.Acl;
import org.bremersee.acl.PermissionConstants;
import org.bremersee.acl.model.AccessControlList;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.json.JsonMapper;

/**
 * The jackson test.
 *
 * @author Christian Bremer
 */
class JacksonTest {

  private final JsonMapper mapper = JsonMapper.builder().build();

  /**
   * Serialize and deserialize.
   */
  @Test
  void serializeAndDeserialize() {
    Acl expected = Acl.builder()
        .owner("junit")
        .addPermissions(PermissionConstants.getAll())
        .addAuthorities(PermissionConstants.READ, List.of("USER", "GUEST"))
        .addAuthorities(PermissionConstants.WRITE, List.of("ADMIN"))
        .build();
    Model model = new Model();
    model.setAcl(expected);
    String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(model);
    Model actual = mapper.readValue(json, Model.class);
    assertEquals(expected, actual.getAcl());
  }

  /**
   * The test model.
   */
  @Data
  static class Model {

    @Schema(implementation = AccessControlList.class)
    @JsonSerialize(using = AclSerializer.class)
    @JsonDeserialize(using = AclDeserializer.class)
    private Acl acl;

    /**
     * Instantiates a new test model.
     */
    public Model() {
      super();
    }
  }
}