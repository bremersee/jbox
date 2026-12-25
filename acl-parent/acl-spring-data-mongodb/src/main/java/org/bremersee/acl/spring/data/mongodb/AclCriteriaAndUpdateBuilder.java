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

package org.bremersee.acl.spring.data.mongodb;

import static org.springframework.core.annotation.AnnotationUtils.findAnnotation;
import static org.springframework.util.ObjectUtils.isEmpty;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.bremersee.acl.AccessEvaluation;
import org.bremersee.acl.Ace;
import org.bremersee.acl.Acl;
import org.bremersee.acl.annotation.AclHolder;
import org.bremersee.acl.model.AccessControlEntryModifications;
import org.bremersee.acl.model.AccessControlListModifications;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.util.Assert;

/**
 * The acl criteria and update builder.
 *
 * @author Christian Bremer
 */
public class AclCriteriaAndUpdateBuilder {

  private final String aclPath;

  /**
   * Instantiates a new acl criteria and update builder.
   *
   * @param aclPath the acl path
   */
  public AclCriteriaAndUpdateBuilder(String aclPath) {
    this.aclPath = Objects.isNull(aclPath) ? "" : aclPath;
  }

  /**
   * Instantiates a new acl criteria and update builder.
   *
   * @param entityClass the entity class
   */
  public AclCriteriaAndUpdateBuilder(Class<?> entityClass) {
    Assert.notNull(entityClass, "Entity class must be present.");
    this.aclPath = Optional
        .ofNullable(findAnnotation(entityClass, AclHolder.class))
        .map(AclHolder::path)
        .orElseThrow(() -> new IllegalArgumentException(String
            .format(
                "Entity class %s must be annotated with %s.",
                entityClass.getSimpleName(), AclHolder.class.getSimpleName())));
  }

  /**
   * Build update acl modification update.
   *
   * @param accessControlListModifications the access control list modifications
   * @return the acl modification update
   */
  public AclModificationUpdate buildUpdate(
      AccessControlListModifications accessControlListModifications) {

    Collection<AccessControlEntryModifications> mods = isEmpty(accessControlListModifications)
        ? List.of()
        : accessControlListModifications.getModificationsDistinct();

    Update addAndSetUpdate = new Update();
    Update removeUpdate = new Update();
    boolean isSomethingRemoved = false;

    for (AccessControlEntryModifications mod : mods) {

      // guest
      addAndSetUpdate.set(
          path(Acl.ENTRIES, mod.getPermission(), Ace.GUEST),
          mod.isGuest());

      // users
      if (!mod.getAddUsers().isEmpty()) {
        addAndSetUpdate = addAndSetUpdate
            .addToSet(path(Acl.ENTRIES, mod.getPermission(), Ace.USERS))
            .each((Object[]) mod.getAddUsers().toArray(new String[0]));
      }
      if (!mod.getRemoveUsers().isEmpty()) {
        isSomethingRemoved = true;
        removeUpdate.pullAll(
            path(Acl.ENTRIES, mod.getPermission(), Ace.USERS),
            mod.getRemoveUsers().toArray(new String[0]));
      }

      // authorities
      if (!mod.getAddAuthorities().isEmpty()) {
        addAndSetUpdate = addAndSetUpdate
            .addToSet(path(Acl.ENTRIES, mod.getPermission(), Ace.AUTHORITIES))
            .each((Object[]) mod.getAddAuthorities().toArray(new String[0]));
      }
      if (!mod.getRemoveAuthorities().isEmpty()) {
        isSomethingRemoved = true;
        removeUpdate.pullAll(
            path(Acl.ENTRIES, mod.getPermission(), Ace.AUTHORITIES),
            mod.getRemoveAuthorities().toArray(new String[0]));
      }
    }
    return AclModificationUpdate.builder()
        .preparationUpdates(isSomethingRemoved ? List.of(addAndSetUpdate) : List.of())
        .finalUpdate(isSomethingRemoved ? removeUpdate : addAndSetUpdate)
        .build();
  }

  /**
   * Build update.
   *
   * @param acl the acl
   * @return the update
   */
  public Update buildUpdate(Acl acl) {
    return Update.update(path(), isEmpty(acl) ? Acl.builder().build() : acl);
  }

  /**
   * Build update.
   *
   * @param newOwner the new owner
   * @return the update
   */
  public Update buildUpdate(String newOwner) {
    return Update.update(path(Acl.OWNER), isEmpty(newOwner) ? "" : newOwner);
  }

  /**
   * Build update owner criteria.
   *
   * @param authentication the authentication
   * @return the criteria
   */
  public Criteria buildUpdateOwnerCriteria(Authentication authentication) {
    Assert.notNull(authentication, "Authentication must be present.");
    Assert.hasText(authentication.getName(), "Username must be present.");
    return Criteria.where(path(Acl.OWNER)).is(authentication.getName());
  }

  /**
   * Build permission criteria.
   *
   * @param authentication the authentication
   * @param accessEvaluation the access evaluation
   * @param withGuest specifies whether guest should be evaluated
   * @param permissions the permissions
   * @return the criteria
   */
  public Optional<Criteria> buildPermissionCriteria(
      Authentication authentication,
      AccessEvaluation accessEvaluation,
      boolean withGuest,
      Collection<String> permissions) {

    Assert.notNull(accessEvaluation, "Access evaluation type must be present.");
    Assert.notEmpty(permissions, "At least one permission must be present.");
    if (isEmpty(authentication) && !withGuest) {
      return Optional.empty();
    }
    List<Criteria> criteriaList = Set.copyOf(permissions).stream()
        .flatMap(permission -> createAccessCriteria(authentication, withGuest, permission).stream())
        .toList();
    Criteria permissionCriteria;
    if (criteriaList.isEmpty()) {
      permissionCriteria = null;
    } else if (criteriaList.size() == 1) {
      permissionCriteria = criteriaList.getFirst();
    } else {
      permissionCriteria = accessEvaluation.isAnyPermission()
          ? new Criteria().orOperator(criteriaList)
          : new Criteria().andOperator(criteriaList);
    }
    if (isEmpty(authentication) || isEmpty(authentication.getName())) {
      return Optional.ofNullable(permissionCriteria);
    }
    Criteria ownerCriteria = Criteria.where(path(Acl.OWNER)).is(authentication.getName());
    if (isEmpty(permissionCriteria)) {
      return Optional.of(ownerCriteria);
    }
    return Optional.of(new Criteria().orOperator(ownerCriteria, permissionCriteria));
  }

  private Optional<Criteria> createAccessCriteria(
      Authentication authentication,
      boolean withGuest,
      String permission) {

    Criteria guestCriteria = Criteria.where(path(Acl.ENTRIES, permission, Ace.GUEST)).is(true);
    if (isEmpty(authentication)) {
      return withGuest ? Optional.of(guestCriteria) : Optional.empty();
    }
    List<Criteria> criteriaList = new ArrayList<>();
    if (withGuest) {
      criteriaList.add(guestCriteria);
    }
    if (!isEmpty(authentication.getName())) {
      criteriaList.add(Criteria
          .where(path(Acl.ENTRIES, permission, Ace.USERS))
          .all(authentication.getName()));
    }
    criteriaList.addAll(authentication.getAuthorities().stream()
        .map(GrantedAuthority::getAuthority)
        .filter(authority -> !isEmpty(authority))
        .map(authority -> Criteria
            .where(path(Acl.ENTRIES, permission, Ace.AUTHORITIES))
            .all(authority))
        .toList()
    );
    if (criteriaList.isEmpty()) {
      return Optional.empty();
    }
    if (criteriaList.size() == 1) {
      return Optional.of(criteriaList.getFirst());
    }
    return Optional.of(new Criteria().orOperator(criteriaList));
  }

  private String path(String... pathSegments) {
    if (isEmpty(pathSegments)) {
      return aclPath;
    }
    return aclPath + "." + String.join(".", pathSegments);
  }

}
