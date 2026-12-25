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

import java.util.Collection;
import org.springframework.security.core.Authentication;

/**
 * The access evaluator.
 *
 * @author Christian Bremer
 */
public interface AccessEvaluator {

  /**
   * Creates an access evaluator from the given access control list.
   *
   * @param acl the access control list
   * @return the access evaluator
   */
  static AccessEvaluator of(Acl acl) {
    return new AccessEvaluatorImpl(acl);
  }

  /**
   * Determines whether the given user with the given authorities has the specified permission.
   *
   * @param authentication the authentication
   * @param permission the permission
   * @return {@code true} if the user has the permission, otherwise {@code false}
   */
  boolean hasPermission(
      Authentication authentication,
      String permission);

  /**
   * Determines whether the given user with the given authorities has the specified permissions
   * according to the given access evaluation type.
   *
   * @param authentication the authentication
   * @param accessEvaluation the access evaluation type
   * @param permissions the permissions
   * @return {@code true} if the user has the permissions, otherwise {@code false}
   */
  default boolean hasPermissions(
      Authentication authentication,
      AccessEvaluation accessEvaluation,
      Collection<String> permissions) {

    if (accessEvaluation.isAnyPermission()) {
      return permissions.stream()
          .anyMatch(permission -> hasPermission(authentication, permission));
    } else {
      return !permissions.isEmpty() && permissions.stream()
          .allMatch(permission -> hasPermission(authentication, permission));
    }
  }

}
