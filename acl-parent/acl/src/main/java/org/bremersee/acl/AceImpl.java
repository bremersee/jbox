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

import static java.util.Collections.unmodifiableSortedSet;

import java.util.SortedSet;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * The ace implementation.
 *
 * @author Christian Bremer
 */
@ToString
@EqualsAndHashCode
class AceImpl implements Ace {

  private final boolean guestFlag;

  private final SortedSet<String> userSet;

  private final SortedSet<String> authoritySet;

  /**
   * Instantiates a new ace.
   *
   * @param guest the guest
   * @param users the users
   * @param authorities the authorities
   */
  AceImpl(
      boolean guest,
      SortedSet<String> users,
      SortedSet<String> authorities) {

    this.guestFlag = guest;
    this.userSet = unmodifiableSortedSet(users);
    this.authoritySet = unmodifiableSortedSet(authorities);
  }

  @Override
  public boolean isGuest() {
    return guestFlag;
  }

  @Override
  public SortedSet<String> getUsers() {
    return userSet;
  }

  @Override
  public SortedSet<String> getAuthorities() {
    return authoritySet;
  }

}
