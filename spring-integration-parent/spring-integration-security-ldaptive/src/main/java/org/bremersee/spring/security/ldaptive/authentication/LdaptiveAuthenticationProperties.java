/*
 * Copyright 2014 the original author or authors.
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

package org.bremersee.spring.security.ldaptive.authentication;

import static java.util.Objects.nonNull;
import static org.springframework.util.ObjectUtils.isEmpty;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.Data;
import org.bremersee.spring.security.core.mapping.CaseTransformation;
import org.ldaptive.SearchScope;

/**
 * The ldaptive authentication properties.
 *
 * @author Christian Bremer
 */
@Data
public class LdaptiveAuthenticationProperties implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * The user base dn (like 'ou=people,dc=example,dc=org'). This value is always required.
   */
  protected String userBaseDn;

  /**
   * A list with refused usernames.
   */
  protected List<String> refusedUsernames;

  /**
   * The object class of the user (like 'inetOrgPerson'). The selected template contains a default.
   */
  protected String userObjectClass;

  /**
   * The username attribute of the user (like 'uid' or 'sAMAccountName'). The selected template
   * contains a default.
   */
  protected String usernameAttribute;

  /**
   * The password attribute of the user (like 'userPassword'). If it is empty, a simple user bind
   * will be done with the credentials of the user for authentication. If it is present, the
   * connection to the ldap server must be done by a 'global' user and a password encoder that fits
   * your requirements must be present. The default password encoder only supports SHA, that is
   * insecure.
   */
  protected String passwordAttribute;

  /**
   * The password last set attribute (like 'pwdLastSet') can be used to activate the remember-me
   * functionality.
   */
  protected String passwordLastSetAttribute;

  /**
   * The filter to find the user. If it is empty, it will be generated from {@code userObjectClass}
   * and {@code usernameAttribute} like this {@code (&(objectClass=inetOrgPerson)(uid={0}))}.
   */
  protected String userFindOneFilter;

  /**
   * The scope to find a user. Default is 'one level'.
   */
  protected SearchScope userFindOneSearchScope;

  /**
   * The first name attribute of the user. Default is 'givenName'.
   */
  protected String firstNameAttribute;

  /**
   * The last name attribute of the user. Default is 'sn'.
   */
  protected String lastNameAttribute;

  /**
   * The email attribute of the user. Default is 'mail';
   */
  protected String emailAttribute;

  /**
   * The account control evaluator.
   */
  protected AccountControlEvaluatorProperty accountControlEvaluator;

  /**
   * The group fetch strategy.
   */
  protected GroupFetchStrategy groupFetchStrategy;

  /**
   * The member attribute.
   */
  protected String memberAttribute;

  /**
   * The group base dn (like 'ou=groups,dc=example,dc=org'). It's only required, if
   * {@code groupFetchStrategy} is set to {@code GROUP_CONTAINS_USERS}.
   */
  protected String groupBaseDn;

  /**
   * The group search scope. It's only required, if {@code groupFetchStrategy} is set to
   * {@code GROUP_CONTAINS_USERS},
   */
  protected SearchScope groupSearchScope;

  /**
   * The group object class. It's only required, if {@code groupFetchStrategy} is set to
   * {@code GROUP_CONTAINS_USERS}
   */
  protected String groupObjectClass;

  /**
   * The group id attribute. It's only required, if {@code groupFetchStrategy} is set to
   * {@code GROUP_CONTAINS_USERS}
   */
  protected String groupIdAttribute;

  /**
   * The group member attribute. It's only required, if {@code groupFetchStrategy} is set to
   * {@code GROUP_CONTAINS_USERS}
   */
  protected String groupMemberAttribute;

  /**
   * The group member format. It's only required, if {@code groupFetchStrategy} is set to
   * {@code GROUP_CONTAINS_USERS}
   */
  protected String groupMemberFormat;

  /**
   * The role mapping.
   */
  protected GrantedAuthorityMapping roleMapping;

  /**
   * Instantiates new ldaptive authentication properties.
   */
  public LdaptiveAuthenticationProperties() {
    super();
  }

  /**
   * The ldaptive authentication properties with defaults.
   *
   * @author Christian Bremer
   */
  public static class WithDefaults extends LdaptiveAuthenticationProperties {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Instantiates a new ldaptive authentication properties with defaults.
     */
    public WithDefaults() {
      refusedUsernames = new ArrayList<>();

      userObjectClass = "inetOrgPerson";
      usernameAttribute = "uid";

      userFindOneSearchScope = SearchScope.ONELEVEL;
      firstNameAttribute = "givenName";
      lastNameAttribute = "sn";
      emailAttribute = "mail";
      memberAttribute = "memberOf";
      accountControlEvaluator = AccountControlEvaluatorProperty.NONE;

      groupFetchStrategy = GroupFetchStrategy.USER_CONTAINS_GROUPS;
      groupObjectClass = "groupOfUniqueNames";
      groupMemberAttribute = "uniqueMember";
      groupSearchScope = SearchScope.ONELEVEL;
      roleMapping = new GrantedAuthorityMapping();
    }

    /**
     * Get user find one filter.
     *
     * @return the user find one filter
     */
    @Override
    public String getUserFindOneFilter() {
      if (isEmpty(userFindOneFilter)
          && !isEmpty(getUserObjectClass())
          && !isEmpty(getUsernameAttribute())) {
        return String
            .format("(&(objectClass=%s)(%s={0}))", getUserObjectClass(), getUsernameAttribute());
      }
      return userFindOneFilter;
    }

  }

  /**
   * The group fetch strategy.
   *
   * @author Christian Bremer
   */
  public enum GroupFetchStrategy {

    /**
     * Groups will not be fetched.
     */
    NONE,

    /**
     * User contains groups group-fetch strategy.
     */
    USER_CONTAINS_GROUPS,

    /**
     * Group contains users group-fetch strategy.
     */
    GROUP_CONTAINS_USERS
  }

  /**
   * The granted authority mapping.
   *
   * @author Christian Bremer
   */
  @Data
  public static class GrantedAuthorityMapping implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * The default authorities.
     */
    private List<String> defaults = new ArrayList<>();

    /**
     * The exact replacements (case-insensitive.
     */
    private List<SimpleMapping> exactReplacements = new ArrayList<>();

    /**
     * The regex replacements (case-insensitive).
     */
    private List<StringReplacement> regexReplacements;

    /**
     * The authority case transformation.
     */
    private CaseTransformation caseTransformation = CaseTransformation.NONE;

    /**
     * Instantiates a new granted authority mapping.
     */
    public GrantedAuthorityMapping() {
      super();
    }

    /**
     * Returns a map that contains the original name as key and the replacement as value.
     *
     * @return the map
     */
    public Map<String, String> toExactReplacements() {
      return Stream.ofNullable(getExactReplacements())
          .flatMap(Collection::stream)
          .filter(Objects::nonNull)
          .filter(e -> !isEmpty(e.getSource()) && !isEmpty(e.getTarget()))
          .collect(Collectors.toMap(
              SimpleMapping::getSource,
              SimpleMapping::getTarget,
              (first, second) -> first,
              LinkedHashMap::new));
    }

    /**
     * Returns a map that contains the regex as key and the replacement as value.
     *
     * @return the map
     */
    public Map<String, String> toRegexReplacements() {
      return Stream.ofNullable(getRegexReplacements())
          .flatMap(Collection::stream)
          .filter(Objects::nonNull)
          .filter(e -> !isEmpty(e.getRegex()) && nonNull(e.getReplacement()))
          .collect(Collectors.toMap(
              StringReplacement::getRegex,
              StringReplacement::getReplacement,
              (first, second) -> first,
              LinkedHashMap::new));
    }

  }

  /**
   * The string replacement.
   *
   * @author Christian Bremer
   */
  @Data
  public static class StringReplacement implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * The regular expression to which the string is to be matched. '{@code [- ]}' for example would
     * replace every '-' and every space.
     */
    private String regex;

    /**
     * The string to be substituted for each match.
     */
    private String replacement;

    /**
     * Instantiates a new string replacement.
     */
    public StringReplacement() {
      super();
    }
  }

  /**
   * The simple mapping.
   *
   * @author Christian Bremer
   */
  @Data
  public static class SimpleMapping implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * The value from the ldap (like 'developers').
     */
    private String source;

    /**
     * The value in the spring security context (like 'ROLE_DEVELOPER').
     */
    private String target;

    /**
     * Instantiates a new simple mapping.
     */
    public SimpleMapping() {
      super();
    }
  }

}
