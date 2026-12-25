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

import static java.util.Objects.isNull;

import java.util.Collection;
import java.util.Objects;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.util.ObjectUtils;

/**
 * The default access evaluator implementation.
 *
 * @author Christian Bremer
 */
class AccessEvaluatorImpl implements AccessEvaluator {

  private final Acl acl;

  /**
   * Instantiates a new access evaluator.
   *
   * @param acl the acl
   */
  AccessEvaluatorImpl(Acl acl) {
    this.acl = acl;
  }

  @Override
  public boolean hasPermission(
      Authentication authentication,
      String permission) {

    if (isNull(acl)) {
      return false;
    }
    if (isNull(permission)) {
      return false;
    }
    Ace ace = acl.getPermissionMap().getOrDefault(permission, Ace.empty());
    if (isNull(authentication)) {
      return ace.isGuest();
    }
    if (ace.isGuest()) {
      return true;
    }
    String username = Objects.requireNonNullElse(authentication.getName(), "");
    if (!username.isBlank() && username.equals(acl.getOwner())) {
      return true;
    }
    if (ace.getUsers().contains(username)) {
      return true;
    }
    Collection<? extends GrantedAuthority> grantedAuthorities = authentication.getAuthorities();
    if (ObjectUtils.isEmpty(grantedAuthorities)) {
      return false;
    }
    return grantedAuthorities.stream()
        .map(GrantedAuthority::getAuthority)
        .anyMatch(authority -> ace.getAuthorities().contains(authority));
  }
}
