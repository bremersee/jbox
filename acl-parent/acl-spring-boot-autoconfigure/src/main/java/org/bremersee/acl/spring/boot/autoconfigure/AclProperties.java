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

import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.bremersee.acl.PermissionConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * The acl properties.
 *
 * @author Christian Bremer
 */
@ConfigurationProperties(prefix = "bremersee.acl")
@Data
public class AclProperties {

  private AclMapperProperties mapper = new AclMapperProperties();

  /**
   * Instantiates a new acl properties.
   */
  public AclProperties() {
    super();
  }

  /**
   * The acl mapper properties.
   *
   * @author Christian Bremer
   */
  @Data
  public static class AclMapperProperties {

    /**
     * The default permissions.
     */
    private List<String> defaultPermissions = new ArrayList<>(PermissionConstants.getAll());

    /**
     * Specifies whether to hide admin authorities.
     */
    private boolean hideAdminAuthorities = false;

    /**
     * The admin authorities.
     */
    private List<String> adminAuthorities = new ArrayList<>();

    /**
     * Instantiates a new acl mapper properties.
     */
    public AclMapperProperties() {
      super();
    }
  }
}
