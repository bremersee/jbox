/*
 * Copyright 2024-2027 the original author or authors.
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

package org.bremersee.spring.boot.autoconfigure.security.authentication;

import static java.util.Objects.nonNull;
import static java.util.Objects.requireNonNullElseGet;
import static org.springframework.util.ObjectUtils.isEmpty;

import java.io.Serial;
import java.io.Serializable;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.ToString.Exclude;
import org.bremersee.spring.security.core.NormalizedAuthenticationSettings;
import org.bremersee.spring.security.core.NormalizedPrincipalDetails;
import org.bremersee.spring.security.core.NormalizedUserDetails;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * The authentication properties.
 *
 * @author Christian Bremer
 */
@ConfigurationProperties(prefix = "bremersee.authentication")
@Data
public class AuthenticationProperties {

  /**
   * The group prefix.
   */
  private String groupPrefix = NormalizedAuthenticationSettings.DEFAULT_GROUP_PREFIX;

  /**
   * The role prefix.
   */
  private String rolePrefix = NormalizedAuthenticationSettings.DEFAULT_ROLE_PREFIX;

  /**
   * The scope prefix.
   */
  private String scopePrefix = NormalizedAuthenticationSettings.DEFAULT_SCOPE_PREFIX;

  /**
   * The remember-me properties.
   */
  private RememberMeProperties rememberMe = new RememberMeProperties();

  /**
   * The jwt converter properties.
   */
  private JwtConverterProperties jwtConverter = new JwtConverterProperties();

  /**
   * The ldaptive properties.
   */
  private LdaptiveProperties ldaptive = new LdaptiveProperties();

  /**
   * The actuator properties.
   */
  private ActuatorProperties actuator = new ActuatorProperties();

  /**
   * The in-memory properties.
   */
  private InMemoryProperties inMemory = new InMemoryProperties();

  /**
   * Instantiates new authentication properties.
   */
  public AuthenticationProperties() {
    super();
  }

  /**
   * To normalized authentication settings.
   *
   * @return the normalized authentication settings
   */
  public NormalizedAuthenticationSettings toNormalizedAuthenticationSettings() {
    return NormalizedAuthenticationSettings.builder()
        .groupPrefix(getGroupPrefix())
        .rolePrefix(getRolePrefix())
        .scopePrefix(getScopePrefix())
        .build();
  }

  /**
   * The remember-me properties.
   *
   * @author Christian Bremer
   */
  @Data
  public static class RememberMeProperties {

    /**
     * The key.
     */
    @Exclude
    private String key;

    /**
     * Specifies whether remember-me is always activated.
     */
    private Boolean alwaysRemember;

    /**
     * The cookie name.
     */
    private String cookieName;

    /**
     * The cookie domain.
     */
    private String cookieDomain;

    /**
     * Specifies whether to use secure cookie.
     */
    private Boolean useSecureCookie;

    /**
     * The parameter name (default remember-me).
     */
    private String parameterName;

    /**
     * The token validity in seconds (default two weeks).
     */
    private Integer tokenValiditySeconds;

    /**
     * Instantiates new remember-me properties.
     */
    public RememberMeProperties() {
      super();
    }
  }

  /**
   * The jwt converter properties.
   *
   * @author Christian Bremer
   */
  @Data
  public static class JwtConverterProperties {

    /**
     * The json path to the username.
     */
    private String nameJsonPath = "$.sub";

    /**
     * The json path to the username.
     */
    private String preferredNameJsonPath = "$.preferred_username";

    /**
     * The json path to the first name.
     */
    private String firstNameJsonPath = "$.given_name";

    /**
     * The json path to the last name.
     */
    private String lastNameJsonPath = "$.family_name";

    /**
     * The json path to the email.
     */
    private String emailJsonPath = "$.email";

    /**
     * The json path to the groups.
     */
    private String groupsJsonPath = "$.memberships";

    /**
     * Specifies whether the groups are represented as a json array or as a list separated by
     * {@link #getGroupsValueSeparator()}.
     */
    private boolean groupsValueList = true;

    /**
     * The groups separator to use if {@link #isGroupsValueList()} is set to {@code false}.
     */
    private String groupsValueSeparator = " ";

    /**
     * The group mapping.
     */
    private GrantedAuthorityMapping groupMapping = new GrantedAuthorityMapping();

    /**
     * The json path to the roles.
     */
    private String rolesJsonPath = "$.realm_access.roles";

    /**
     * Specifies whether the roles are represented as a json array or as a list separated by
     * {@link #getRolesValueSeparator()}.
     */
    private boolean rolesValueList = true;

    /**
     * The roles separator to use if {@link #isRolesValueList()} is set to {@code false}.
     */
    private String rolesValueSeparator = " ";

    /**
     * The role mapping.
     */
    private GrantedAuthorityMapping roleMapping = new GrantedAuthorityMapping();

    /**
     * The json path to the scopes.
     */
    private String scopesJsonPath = "$.scope";

    /**
     * Specifies whether the scopes are represented as a json array or as a list separated by
     * {@link #getScopesValueSeparator()}.
     */
    private boolean scopesValueList = false;

    /**
     * The scopes separator to use if {@link #isScopesValueList()} is set to {@code false}.
     */
    private String scopesValueSeparator = " ";

    /**
     * The scope mapping.
     */
    private GrantedAuthorityMapping scopeMapping = new GrantedAuthorityMapping();

    /**
     * Instantiates new jwt converter properties.
     */
    public JwtConverterProperties() {
      super();
    }

  }

  /**
   * The ldaptive properties.
   *
   * @author Christian Bremer
   */
  @Data
  public static class LdaptiveProperties {

    /**
     * The ldap template with default configuration properties.
     */
    private Template template = Template.ACTIVE_DIRECTORY;

    /**
     * The user base dn (like 'ou=people,dc=example,dc=org'). This value is always required.
     */
    private String userBaseDn;

    /**
     * A list with refused usernames.
     */
    private List<String> refusedUsernames;

    /**
     * The object class of the user (like 'inetOrgPerson'). The selected template contains a
     * default.
     */
    private String userObjectClass;

    /**
     * The username attribute of the user (like 'uid' or 'sAMAccountName'). The selected template
     * contains a default.
     */
    private String usernameAttribute;

    /**
     * The password attribute of the user (like 'userPassword'). If it is empty, a simple user bind
     * will be done with the credentials of the user for authentication. If it is present, the
     * connection to the ldap server must be done by a 'global' user and a password encoder that
     * fits your requirements must be present. The default password encoder only supports SHA, that
     * is insecure.
     */
    private String passwordAttribute;

    /**
     * The password last set attribute (like 'pwdLastSet') can be used to activate the remember-me
     * functionality.
     */
    private String passwordLastSetAttribute;

    /**
     * The filter to find the user. If it is empty, it will be generated from 'userObjectClass' and
     * 'usernameAttribute' like this '(&(objectClass=inetOrgPerson)(uid={0}))'.
     */
    private String userFindOneFilter;

    /**
     * The scope to find a user. Default is 'one level'.
     */
    private SearchScope userFindOneSearchScope;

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
    private String emailAttribute;

    /**
     * The account control evaluator.
     */
    private AccountControlEvaluatorProperty accountControlEvaluator;

    /**
     * The group fetch strategy.
     */
    private GroupFetchStrategy groupFetchStrategy;

    /**
     * The member attribute.
     */
    private String memberAttribute;

    /**
     * The group base dn (like 'ou=groups,dc=example,dc=org'). It's only required, if
     * {@code groupFetchStrategy} is set to {@code GROUP_CONTAINS_USERS}.
     */
    private String groupBaseDn;

    /**
     * The group search scope. It's only required, if {@code groupFetchStrategy} is set to
     * {@code GROUP_CONTAINS_USERS},
     */
    private SearchScope groupSearchScope;

    /**
     * The group object class. It's only required, if {@code groupFetchStrategy} is set to
     * {@code GROUP_CONTAINS_USERS}
     */
    private String groupObjectClass;

    /**
     * The group id attribute. It's only required, if {@code groupFetchStrategy} is set to
     * {@code GROUP_CONTAINS_USERS}
     */
    private String groupIdAttribute;

    /**
     * The group member attribute. It's only required, if {@code groupFetchStrategy} is set to
     * {@code GROUP_CONTAINS_USERS}
     */
    private String groupMemberAttribute;

    /**
     * The group member format. It's only required, if {@code groupFetchStrategy} is set to
     * {@code GROUP_CONTAINS_USERS}
     */
    private String groupMemberFormat;

    /**
     * The role mapping.
     */
    private GrantedAuthorityMapping roleMapping = new GrantedAuthorityMapping();

    /**
     * Instantiates new ldaptive properties.
     */
    public LdaptiveProperties() {
      super();
    }

    /**
     * The search scope.
     */
    public enum SearchScope {

      /**
       * Base object search.
       */
      OBJECT,

      /**
       * Single level search.
       */
      ONELEVEL,

      /**
       * Whole subtree search.
       */
      SUBTREE,

      /**
       * Subordinate subtree search. See draft-sermersheim-ldap-subordinate-scope.
       */
      SUBORDINATE
    }

    /**
     * The account control evaluator property.
     *
     * @author Christian Bremer
     */
    public enum AccountControlEvaluatorProperty {

      /**
       * The None.
       */
      NONE,

      /**
       * The Active directory.
       */
      ACTIVE_DIRECTORY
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
     * The templates for ldap authentication.
     *
     * @author Christian Bremer
     */
    public enum Template {

      /**
       * Active directory template.
       */
      ACTIVE_DIRECTORY,

      /**
       * Open ldap template.
       */
      OPEN_LDAP,

      /**
       * User contains groups template.
       */
      USER_CONTAINS_GROUPS,

      /**
       * Group contains users template.
       */
      GROUP_CONTAINS_USERS
    }
  }

  /**
   * The granted authority mapping.
   *
   * @author Christian Bremer
   */
  @Data
  public static class GrantedAuthorityMapping {

    /**
     * The default authorities.
     */
    private List<String> defaults = new ArrayList<>();

    /**
     * The exact replacements (case-insensitive).
     */
    private List<SimpleMapping> exactReplacements = new ArrayList<>();

    /**
     * The regex replacements (case-insensitive).
     */
    private List<StringReplacement> regexReplacements;

    /**
     * The authority case transformation.
     */
    private CaseTransformation caseTransformation;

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
   * The simple mapping.
   *
   * @author Christian Bremer
   */
  @Data
  public static class SimpleMapping {

    private String source;

    private String target;

    /**
     * Instantiates a new simple mapping.
     */
    public SimpleMapping() {
      super();
    }
  }

  /**
   * The case transformation.
   *
   * @author Christian Bremer
   */
  public enum CaseTransformation {

    /**
     * None case transformation.
     */
    NONE,

    /**
     * To upper case transformation.
     */
    TO_UPPER_CASE,

    /**
     * To lower case transformation.
     */
    TO_LOWER_CASE
  }

  /**
   * The string replacement.
   *
   * @author Christian Bremer
   */
  @Data
  public static class StringReplacement {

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
   * The actuator properties.
   *
   * @author Christian Bremer
   */
  @Data
  public static class ActuatorProperties {

    private List<String> readAuthorities = new ArrayList<>();

    private List<String> writeAuthorities = new ArrayList<>();

    /**
     * Instantiates actuator properties.
     */
    public ActuatorProperties() {
      super();
    }

    /**
     * Gets read authorities.
     *
     * @return the read authorities
     */
    public List<String> getReadAuthorities() {
      if (isEmpty(readAuthorities)) {
        return List.of("ROLE_ADMIN", "ROLE_ACTUATOR", "ROLE_ACTUATOR_ADMIN");
      }
      return readAuthorities;
    }

    /**
     * Gets write authorities.
     *
     * @return the write authorities
     */
    public List<String> getWriteAuthorities() {
      if (isEmpty(writeAuthorities)) {
        return List.of("ROLE_ADMIN", "ROLE_ACTUATOR_ADMIN");
      }
      return writeAuthorities;
    }
  }

  /**
   * The in-memory properties.
   *
   * @author Christian Bremer
   */
  @Data
  public static class InMemoryProperties {

    /**
     * Specifies whether an in-memory user details service should be created or not. Default is
     * {@code false}.
     */
    private boolean enabled;

    /**
     * The users.
     */
    private List<SimpleUser> users = new ArrayList<>();

    /**
     * Instantiates new in-memory properties.
     */
    public InMemoryProperties() {
      super();
    }

    /**
     * Build user details.
     *
     * @param passwordEncoder the password encoder
     * @return the list
     */
    public List<NormalizedPrincipalDetails> buildUserDetails(PasswordEncoder passwordEncoder) {
      PasswordEncoder encoder = requireNonNullElseGet(
          passwordEncoder,
          PasswordEncoderFactories::createDelegatingPasswordEncoder);
      return getUsers().stream()
          .map(user -> NormalizedUserDetails.builder()
              .username(user.getName())
              .password(nonNull(user.getPassword()) ? encoder.encode(user.getPassword()) : null)
              .firstName(user.getFirstName())
              .lastName(user.getLastName())
              .email(user.getEmail())
              .authorities(user.getAuthorities().stream()
                  .filter(auth -> !isEmpty(auth))
                  .map(SimpleGrantedAuthority::new)
                  .toList())
              .build())
          .map(NormalizedPrincipalDetails.class::cast)
          .toList();
    }
  }

  /**
   * The simple user.
   *
   * @author Christian Bremer
   */
  @Getter
  @Setter
  @ToString(exclude = "password")
  @EqualsAndHashCode(exclude = "password")
  public static class SimpleUser implements Serializable, Principal {

    @Serial
    private static final long serialVersionUID = -1393400622632455935L;

    /**
     * The username.
     */
    private String name;

    /**
     * The password.
     */
    private String password;

    /**
     * The first name (optional).
     */
    private String firstName;

    /**
     * The last name (optional).
     */
    private String lastName;

    /**
     * The email (optional).
     */
    private String email;

    /**
     * The granted authorities.
     */
    private List<String> authorities = new ArrayList<>();

    /**
     * Instantiates a new simple user.
     */
    public SimpleUser() {
      super();
    }
  }

}
