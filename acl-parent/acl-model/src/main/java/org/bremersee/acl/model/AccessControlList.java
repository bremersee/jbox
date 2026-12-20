/*
 * Copyright 2022-2026 the original author or authors.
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

package org.bremersee.acl.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Collection;
import java.util.List;
import org.immutables.value.Value;
import org.immutables.value.Value.Style.ImplementationVisibility;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonSerialize;

/**
 * Specifies permissions and who is granted.
 *
 * @author Christian Bremer
 */
@Schema(name = "AccessControlList", description = "Specifies permissions and who is granted.")
@Value.Style(
    visibility = ImplementationVisibility.PUBLIC,
    overshadowImplementation = true,
    depluralize = true,
    jdk9Collections = true,
    get = {"get*", "is*"},
    withUnaryOperator = "with*")
@Value.Immutable
@JsonTypeName("AccessControlList")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonSerialize(as = ImmutableAccessControlList.class)
@JsonDeserialize(as = ImmutableAccessControlList.class)
public interface AccessControlList {

  /**
   * Creates new builder.
   *
   * @return the access control list builder
   */
  static ImmutableAccessControlList.Builder builder() {
    return ImmutableAccessControlList.builder();
  }

  /**
   * The owner is always granted and can only be changed by the owner.
   *
   * @return the owner
   */
  @Schema(description = "The owner is always granted and can only be changed by the owner.")
  @Value.Default
  default String getOwner() {
    return "";
  }

  /**
   * Get entries.
   *
   * @return the entries
   */
  @Schema(description = "The access control entries.")
  @Value.Default
  default Collection<AccessControlEntry> getEntries() {
    return List.of();
  }

}
