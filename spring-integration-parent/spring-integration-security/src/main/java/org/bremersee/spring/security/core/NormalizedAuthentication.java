/*
 * Copyright 2024-2026 the original author or authors.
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

import static org.springframework.util.ObjectUtils.isEmpty;

import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

/**
 * The normalized authentication.
 *
 * @author Christian Bremer
 */
public interface NormalizedAuthentication extends Authentication {

  /**
   * Returns the normalized principal.
   *
   * @return the normalized principal
   */
  @Override
  NormalizedPrincipal getPrincipal();

  /**
   * Gets settings.
   *
   * @return the settings
   */
  @NonNull
  default NormalizedAuthenticationSettings getSettings() {
    return NormalizedAuthenticationSettings.builder().build();
  }

  /**
   * Gets granted authority names.
   *
   * @return the granted authority names
   */
  @NonNull
  default Set<String> getGrantedAuthorityNames() {
    Collection<? extends GrantedAuthority> authorities = getAuthorities();
    if (isEmpty(authorities)) {
      return Set.of();
    }
    return authorities.stream()
        .map(GrantedAuthority::getAuthority)
        .collect(Collectors.toSet());
  }

  /**
   * Gets group names.
   *
   * @return the group names
   */
  @NonNull
  default Set<String> getGroupNames() {
    return getGrantedAuthorityNames().stream()
        .filter(authority -> authority.startsWith(getSettings().getGroupPrefix()))
        .map(authority -> authority.substring(getSettings().getGroupPrefix().length()))
        .collect(Collectors.toSet());
  }

  /**
   * Gets role names.
   *
   * @return the role names
   */
  @NonNull
  default Set<String> getRoleNames() {
    return getGrantedAuthorityNames().stream()
        .filter(authority -> authority.startsWith(getSettings().getRolePrefix()))
        .map(authority -> authority.substring(getSettings().getRolePrefix().length()))
        .collect(Collectors.toSet());
  }

  /**
   * Gets scopes.
   *
   * @return the scopes
   */
  @NonNull
  default Set<String> getScopes() {
    return getGrantedAuthorityNames().stream()
        .filter(authority -> authority.startsWith(getSettings().getScopePrefix()))
        .map(authority -> authority.substring(getSettings().getScopePrefix().length()))
        .collect(Collectors.toSet());
  }

  /**
   * Has granted authority.
   *
   * @param authority the authority
   * @return the boolean
   */
  default boolean hasGrantedAuthority(@Nullable String authority) {
    return Optional.ofNullable(authority)
        .map(a -> getGrantedAuthorityNames().contains(a))
        .orElse(false);
  }

  /**
   * Has any granted authority.
   *
   * @param authorities the authorities
   * @return the boolean
   */
  default boolean hasAnyGrantedAuthority(@Nullable Collection<String> authorities) {
    return Optional.ofNullable(authorities)
        .map(col -> col.stream().anyMatch(this::hasGrantedAuthority))
        .orElse(false);
  }

  /**
   * Has any granted authority.
   *
   * @param authorities the authorities
   * @return the boolean
   */
  default boolean hasAnyGrantedAuthority(@Nullable String... authorities) {
    return Optional.ofNullable(authorities)
        .map(arr -> hasAnyGrantedAuthority(Arrays.asList(arr)))
        .orElse(false);
  }

  /**
   * Has role boolean.
   *
   * @param roleName the role name
   * @return the boolean
   */
  default boolean hasRole(@Nullable String roleName) {
    return Optional.ofNullable(roleName)
        .map(name -> name.startsWith(getSettings().getRolePrefix())
            ? name.substring(getSettings().getRolePrefix().length())
            : name)
        .map(name -> getRoleNames().contains(name))
        .orElse(false);
  }

  /**
   * Has any role boolean.
   *
   * @param roleNames the role names
   * @return the boolean
   */
  default boolean hasAnyRole(@Nullable Collection<String> roleNames) {
    return Optional.ofNullable(roleNames)
        .map(col -> col.stream().anyMatch(this::hasRole))
        .orElse(false);
  }

  /**
   * Has any role boolean.
   *
   * @param roleNames the role names
   * @return the boolean
   */
  default boolean hasAnyRole(@Nullable String... roleNames) {
    return Optional.ofNullable(roleNames)
        .map(arr -> hasAnyRole(Arrays.asList(arr)))
        .orElse(false);
  }

  /**
   * Has scope boolean.
   *
   * @param scope the scope
   * @return the boolean
   */
  default boolean hasScope(@Nullable String scope) {
    return Optional.ofNullable(scope)
        .map(name -> name.startsWith(getSettings().getScopePrefix())
            ? name.substring(getSettings().getScopePrefix().length())
            : name)
        .map(name -> getScopes().contains(name))
        .orElse(false);
  }

  /**
   * Has any scope boolean.
   *
   * @param scopes the scopes
   * @return the boolean
   */
  default boolean hasAnyScope(@Nullable Collection<String> scopes) {
    return Optional.ofNullable(scopes)
        .map(col -> col.stream().anyMatch(this::hasScope))
        .orElse(false);
  }

  /**
   * Has any scope boolean.
   *
   * @param scopes the scopes
   * @return the boolean
   */
  default boolean hasAnyScope(@Nullable String... scopes) {
    return Optional.ofNullable(scopes)
        .map(arr -> hasAnyScope(Arrays.asList(arr)))
        .orElse(false);
  }

  /**
   * Is in group.
   *
   * @param groupName the group name
   * @return the boolean
   */
  default boolean isInGroup(@Nullable String groupName) {
    return Optional.ofNullable(groupName)
        .map(name -> name.startsWith(getSettings().getGroupPrefix())
            ? name.substring(getSettings().getGroupPrefix().length())
            : name)
        .map(name -> getGroupNames().contains(name))
        .orElse(false);
  }

  /**
   * Is in any group.
   *
   * @param groupNames the group names
   * @return the boolean
   */
  default boolean isInAnyGroup(@Nullable Collection<String> groupNames) {
    return Optional.ofNullable(groupNames)
        .map(col -> col.stream().anyMatch(this::isInGroup))
        .orElse(false);
  }

  /**
   * Is in any group.
   *
   * @param groupNames the group names
   * @return the boolean
   */
  default boolean isInAnyGroup(@Nullable String... groupNames) {
    return Optional.ofNullable(groupNames)
        .map(arr -> isInAnyGroup(Arrays.asList(arr)))
        .orElse(false);
  }

}
