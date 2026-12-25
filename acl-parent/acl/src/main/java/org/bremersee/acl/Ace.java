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

import static java.util.Objects.nonNull;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.SortedSet;
import java.util.TreeSet;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * The access control entry.
 *
 * @author Christian Bremer
 */
public interface Ace {

  /**
   * The constant GUEST.
   */
  String GUEST = "guest";

  /**
   * The constant USERS.
   */
  String USERS = "users";

  /**
   * The constant AUTHORITIES.
   */
  String AUTHORITIES = "authorities";

  /**
   * Builder ace builder.
   *
   * @return the ace builder
   */
  static AceBuilder builder() {
    return new AceBuilder();
  }

  /**
   * Empty ace.
   *
   * @return the ace
   */
  static Ace empty() {
    return builder().build();
  }

  /**
   * Determines whether guests have access.
   *
   * @return {@code true} if guests have access, otherwise {@code false}
   */
  boolean isGuest();

  /**
   * Gets users.
   *
   * @return the users
   */
  SortedSet<String> getUsers();

  /**
   * Gets authorities.
   *
   * @return the authorities
   */
  SortedSet<String> getAuthorities();

  /**
   * The ace builder.
   *
   * @author Christian Bremer
   */
  @ToString
  @EqualsAndHashCode
  class AceBuilder {

    private boolean guest;

    private final TreeSet<String> users = new TreeSet<>(String::compareToIgnoreCase);

    private final TreeSet<String> authorities = new TreeSet<>(String::compareToIgnoreCase);

    /**
     * Instantiates a new ace builder.
     */
    public AceBuilder() {
      super();
    }

    /**
     * From ace builder.
     *
     * @param ace the ace
     * @return the ace builder
     */
    public AceBuilder from(Ace ace) {
      if (nonNull(ace)) {
        guest(ace.isGuest());
        users(ace.getUsers());
        authorities(ace.getAuthorities());
      }
      return this;
    }

    /**
     * Guest ace builder.
     *
     * @param isGuest the is guest
     * @return the ace builder
     */
    public AceBuilder guest(boolean isGuest) {
      this.guest = isGuest;
      return this;
    }

    /**
     * Users ace builder.
     *
     * @param users the users
     * @return the ace builder
     */
    public AceBuilder users(Collection<String> users) {
      this.users.clear();
      return addUsers(nonNull(users) ? users : List.of());
    }

    /**
     * Add users ace builder.
     *
     * @param users the users
     * @return the ace builder
     */
    public AceBuilder addUsers(Collection<String> users) {
      if (nonNull(users)) {
        users.stream()
            .filter(entry -> nonNull(entry) && !entry.isBlank())
            .forEach(this.users::add);
      }
      return this;
    }

    /**
     * Remove users ace builder.
     *
     * @param users the users
     * @return the ace builder
     */
    public AceBuilder removeUsers(Collection<String> users) {
      if (nonNull(users)) {
        users.stream()
            .filter(Objects::nonNull)
            .forEach(this.users::remove);
      }
      return this;
    }

    /**
     * Sets authorities.
     *
     * @param authorities the authorities
     * @return the ace builder
     */
    public AceBuilder authorities(Collection<String> authorities) {
      this.authorities.clear();
      return addAuthorities(nonNull(authorities) ? authorities : List.of());
    }

    /**
     * Add authorities.
     *
     * @param authorities the authorities
     * @return the ace builder
     */
    public AceBuilder addAuthorities(Collection<String> authorities) {
      if (nonNull(authorities)) {
        authorities.stream()
            .filter(entry -> nonNull(entry) && !entry.isBlank())
            .forEach(this.authorities::add);
      }
      return this;
    }

    /**
     * Remove authorities.
     *
     * @param authorities the authorities
     * @return the ace builder
     */
    public AceBuilder removeAuthorities(Collection<String> authorities) {
      if (nonNull(authorities)) {
        authorities.stream()
            .filter(Objects::nonNull)
            .forEach(this.authorities::remove);
      }
      return this;
    }

    /**
     * Build ace.
     *
     * @return the ace
     */
    public Ace build() {
      return new AceImpl(guest, users, authorities);
    }

  }

}
