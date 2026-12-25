package org.bremersee.spring.security.oauth2.server.resource.authentication;

import org.immutables.value.Value;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;

/**
 * The json path jwt properties.
 *
 * @author Christian Bremer
 */
@Value.Style(
    visibility = Value.Style.ImplementationVisibility.PACKAGE,
    overshadowImplementation = true,
    depluralize = true,
    jdk9Collections = true,
    get = {"get*", "is*"},
    withUnaryOperator = "with*")
@Value.Immutable
public interface JsonPathJwtProperties {

  /**
   * The json path to the username.
   *
   * @return the name json path
   */
  @Value.Default
  default String getNameJsonPath() {
    return "$.sub";
  }

  /**
   * The json path to the preferred username.
   *
   * @return the preferred name json path
   */
  @Value.Default
  default String getPreferredNameJsonPath() {
    return "$.preferred_username";
  }

  /**
   * The json path to the first name.
   *
   * @return the first name json path
   */
  @Value.Default
  default String getFirstNameJsonPath() {
    return "$.given_name";
  }

  /**
   * The json path to the last name.
   *
   * @return the last name json path
   */
  @Value.Default
  default String getLastNameJsonPath() {
    return "$.family_name";
  }

  /**
   * The json path to the email.
   *
   * @return the email json path
   */
  @Value.Default
  default String getEmailJsonPath() {
    return "$.email";
  }

  /**
   * The json path to the groups.
   *
   * @return the groups json path
   */
  @Value.Default
  default String getGroupsJsonPath() {
    return "$.memberships";
  }

  /**
   * Specifies whether the groups are represented as a json array or as a list separated by
   * {@link #getGroupsValueSeparator()}.
   *
   * @return the boolean
   */
  @Value.Default
  default boolean isGroupsValueList() {
    return true;
  }

  /**
   * The groups separator to use if {@link #isGroupsValueList()} is set to {@code false}.
   *
   * @return the groups value separator
   */
  @Value.Default
  default String getGroupsValueSeparator() {
    return " ";
  }

  /**
   * The mapper of groups.
   *
   * @return the groups mapper
   */
  @Value.Default
  default GrantedAuthoritiesMapper getGroupsMapper() {
    return col -> col;
  }

  /**
   * The json path to the roles.
   *
   * @return the roles json path
   */
  @Value.Default
  default String getRolesJsonPath() {
    return "$.realm_access.roles";
  }

  /**
   * Specifies whether the roles are represented as a json array or as a list separated by
   * {@link #getRolesValueSeparator()}.
   *
   * @return the boolean
   */
  @Value.Default
  default boolean isRolesValueList() {
    return true;
  }

  /**
   * The roles separator to use if {@link #isRolesValueList()} is set to {@code false}.
   *
   * @return the roles value separator
   */
  @Value.Default
  default String getRolesValueSeparator() {
    return " ";
  }

  /**
   * The mapper of roles.
   *
   * @return the roles mapper
   */
  @Value.Default
  default GrantedAuthoritiesMapper getRolesMapper() {
    return col -> col;
  }

  /**
   * The json path to the scopes.
   *
   * @return the scopes json path
   */
  @Value.Default
  default String getScopesJsonPath() {
    return "$.scope";
  }

  /**
   * Specifies whether the scopes are represented as a json array or as a list separated by
   * {@link #getScopesValueSeparator()}.
   *
   * @return the boolean
   */
  @Value.Default
  default boolean isScopesValueList() {
    return false;
  }

  /**
   * The scopes separator to use if {@link #isScopesValueList()} is set to {@code false}.
   *
   * @return the scopes value separator
   */
  @Value.Default
  default String getScopesValueSeparator() {
    return " ";
  }

  /**
   * The mapper of scopes.
   *
   * @return the scopes mapper
   */
  @Value.Default
  default GrantedAuthoritiesMapper getScopesMapper() {
    return col -> col;
  }

  /**
   * Gets a new builder.
   *
   * @return the builder
   */
  static Builder builder() {
    return new Builder();
  }

  /**
   * The builder.
   */
  class Builder extends ImmutableJsonPathJwtProperties.Builder {

  }

}
