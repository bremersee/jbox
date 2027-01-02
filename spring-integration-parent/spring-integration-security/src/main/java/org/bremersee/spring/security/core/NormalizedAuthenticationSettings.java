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

package org.bremersee.spring.security.core;

import java.io.Serializable;
import org.immutables.serial.Serial;
import org.immutables.value.Value;

/**
 * The normalized authentication settings.
 *
 * @author Christian Bremer
 */
@Value.Style(
    visibility = Value.Style.ImplementationVisibility.PACKAGE,
    overshadowImplementation = true,
    depluralize = true,
    jdk9Collections = true,
    get = {"get*", "is*"})
@Value.Immutable
@Serial.Version(1L)
public interface NormalizedAuthenticationSettings extends Serializable {

  /**
   * The constant DEFAULT_ROLE_PREFIX.
   */
  String DEFAULT_ROLE_PREFIX = "ROLE_";

  /**
   * The constant DEFAULT_GROUP_PREFIX.
   */
  String DEFAULT_GROUP_PREFIX = "GROUP:";

  /**
   * The constant DEFAULT_SCOPE_PREFIX.
   */
  String DEFAULT_SCOPE_PREFIX = "SCOPE_";

  /**
   * Gets role prefix.
   *
   * @return the role prefix
   */
  @Value.Default
  default String getRolePrefix() {
    return DEFAULT_ROLE_PREFIX;
  }

  /**
   * Gets group prefix.
   *
   * @return the group prefix
   */
  @Value.Default
  default String getGroupPrefix() {
    return DEFAULT_GROUP_PREFIX;
  }

  /**
   * Gets scope prefix.
   *
   * @return the scope prefix
   */
  @Value.Default
  default String getScopePrefix() {
    return DEFAULT_SCOPE_PREFIX;
  }

  /**
   * Gets new builder.
   *
   * @return the builder
   */
  static Builder builder() {
    return new Builder();
  }

  /**
   * The builder.
   */
  class Builder extends ImmutableNormalizedAuthenticationSettings.Builder {

  }

}
