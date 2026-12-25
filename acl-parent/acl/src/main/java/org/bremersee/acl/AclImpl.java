/*
 * Copyright 2019-2026 the original author or authors.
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

package org.bremersee.acl;

import static java.util.Collections.unmodifiableSortedMap;
import static java.util.Objects.nonNull;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * The acl implementation.
 *
 * @author Christian Bremer
 */
@ToString
@EqualsAndHashCode
class AclImpl implements Acl {

  private final String ownerName;

  private final SortedMap<String, Ace> permissionMap;

  AclImpl(String owner, Map<String, Ace> permissionMap) {
    this.ownerName = Objects.requireNonNullElse(owner, "");
    this.permissionMap = unmodifiableSortedMap(permissionMap.entrySet().stream()
        .filter(entry -> nonNull(entry.getKey()) && !entry.getKey().isBlank())
        .collect(Collectors.toMap(
            Entry::getKey,
            Entry::getValue,
            (a, b) -> a,
            () -> new TreeMap<>(String::compareToIgnoreCase))));
  }

  @Override
  public String getOwner() {
    return ownerName;
  }

  @Override
  public SortedMap<String, Ace> getPermissionMap() {
    return permissionMap;
  }

}
