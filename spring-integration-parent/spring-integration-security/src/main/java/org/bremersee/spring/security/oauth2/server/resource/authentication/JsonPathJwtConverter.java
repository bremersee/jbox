/*
 * Copyright 2020-2026 the original author or authors.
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

package org.bremersee.spring.security.oauth2.server.resource.authentication;

import static org.springframework.util.ObjectUtils.isEmpty;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.bremersee.spring.security.core.NormalizedAuthenticationSettings;
import org.bremersee.spring.security.core.NormalizedUser;
import org.jspecify.annotations.NonNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.Assert;

/**
 * The json path jwt converter.
 *
 * @author Christian Bremer
 */
@Getter(AccessLevel.PROTECTED)
@ToString(callSuper = true)
@EqualsAndHashCode
public class JsonPathJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

  private final JsonPathJwtProperties properties;

  private final NormalizedAuthenticationSettings authenticationSettings;

  /**
   * Instantiates a new json path jwt converter.
   *
   * @param properties the properties
   */
  public JsonPathJwtConverter(JsonPathJwtProperties properties) {
    this(properties, null);
  }

  /**
   * Instantiates a new json path jwt converter.
   *
   * @param properties the properties
   * @param authenticationSettings the authentication settings
   */
  public JsonPathJwtConverter(
      JsonPathJwtProperties properties,
      NormalizedAuthenticationSettings authenticationSettings
  ) {

    Assert.notNull(properties, "Properties must not be null.");
    this.properties = properties;
    this.authenticationSettings = Objects.requireNonNullElseGet(
        authenticationSettings,
        () -> NormalizedAuthenticationSettings.builder().build());
  }

  @NonNull
  @Override
  public NormalizedJwtAuthenticationToken convert(@NonNull Jwt source) {
    JsonPathJwtParser parser = new JsonPathJwtParser(source);
    return new NormalizedJwtAuthenticationToken(
        authenticationSettings,
        source,
        new NormalizedUser(
            getUsername(source, parser),
            getPreferredUsername(source, parser),
            getFirstName(parser),
            getLastName(parser),
            getEmail(parser)),
        getGrantedAuthorities(parser));
  }

  /**
   * Gets granted authorities.
   *
   * @param parser the parser
   * @return the granted authorities
   */
  protected Collection<GrantedAuthority> getGrantedAuthorities(JsonPathJwtParser parser) {
    Set<GrantedAuthority> authorities = new LinkedHashSet<>();
    authorities.addAll(getGroups(parser));
    authorities.addAll(getRoles(parser));
    authorities.addAll(getScopes(parser));
    return Collections.unmodifiableSet(authorities);
  }

  /**
   * Gets groups.
   *
   * @param parser the parser
   * @return the groups
   */
  protected Collection<GrantedAuthority> getGroups(JsonPathJwtParser parser) {
    Collection<GrantedAuthority> values = properties.isGroupsValueList()
        ? getGroupsFromList(parser)
        : getGroupsFromValue(parser);
    return Collections.unmodifiableCollection(properties.getGroupsMapper().mapAuthorities(values));
  }

  private Collection<GrantedAuthority> getGroupsFromList(JsonPathJwtParser parser) {
    //noinspection unchecked
    return Stream.ofNullable(properties.getGroupsJsonPath())
        .map(path -> parser.read(path, List.class))
        .filter(Objects::nonNull)
        .map(list -> (List<String>) list)
        .flatMap(Collection::stream)
        .map(SimpleGrantedAuthority::new)
        .collect(Collectors.toSet());
  }

  private Collection<GrantedAuthority> getGroupsFromValue(JsonPathJwtParser parser) {
    return Stream.ofNullable(properties.getGroupsJsonPath())
        .filter(path -> !isEmpty(properties.getGroupsValueSeparator()))
        .map(path -> parser.read(path, String.class))
        .filter(Objects::nonNull)
        .map(value -> value.split(Pattern.quote(properties.getGroupsValueSeparator())))
        .flatMap(Arrays::stream)
        .map(String::valueOf)
        .map(SimpleGrantedAuthority::new)
        .collect(Collectors.toSet());
  }

  /**
   * Gets roles.
   *
   * @param parser the parser
   * @return the roles
   */
  protected Collection<GrantedAuthority> getRoles(JsonPathJwtParser parser) {
    Collection<GrantedAuthority> values = properties.isRolesValueList()
        ? getRolesFromList(parser)
        : getRolesFromValue(parser);
    return Collections.unmodifiableCollection(properties.getRolesMapper().mapAuthorities(values));
  }

  private Collection<GrantedAuthority> getRolesFromList(JsonPathJwtParser parser) {
    //noinspection unchecked
    return Stream.ofNullable(properties.getRolesJsonPath())
        .map(path -> parser.read(path, List.class))
        .filter(Objects::nonNull)
        .map(list -> (List<String>) list)
        .flatMap(Collection::stream)
        .map(SimpleGrantedAuthority::new)
        .collect(Collectors.toSet());
  }

  private Collection<GrantedAuthority> getRolesFromValue(JsonPathJwtParser parser) {
    return Stream.ofNullable(properties.getRolesJsonPath())
        .filter(path -> !isEmpty(properties.getRolesValueSeparator()))
        .map(path -> parser.read(path, String.class))
        .filter(Objects::nonNull)
        .map(value -> value.split(Pattern.quote(properties.getRolesValueSeparator())))
        .flatMap(Arrays::stream)
        .map(String::valueOf)
        .map(SimpleGrantedAuthority::new)
        .collect(Collectors.toSet());
  }

  /**
   * Gets scopes.
   *
   * @param parser the parser
   * @return the scopes
   */
  protected Collection<GrantedAuthority> getScopes(JsonPathJwtParser parser) {
    Collection<GrantedAuthority> values = properties.isScopesValueList()
        ? getScopesFromList(parser)
        : getScopesFromValue(parser);
    return Collections.unmodifiableCollection(properties.getScopesMapper().mapAuthorities(values));
  }

  private Collection<GrantedAuthority> getScopesFromList(JsonPathJwtParser parser) {
    //noinspection unchecked
    return Stream.ofNullable(properties.getScopesJsonPath())
        .map(path -> parser.read(path, List.class))
        .filter(Objects::nonNull)
        .map(list -> (List<String>) list)
        .flatMap(Collection::stream)
        .map(SimpleGrantedAuthority::new)
        .collect(Collectors.toSet());
  }

  private Collection<GrantedAuthority> getScopesFromValue(JsonPathJwtParser parser) {
    return Stream.ofNullable(properties.getScopesJsonPath())
        .filter(path -> !isEmpty(properties.getScopesValueSeparator()))
        .map(path -> parser.read(path, String.class))
        .filter(Objects::nonNull)
        .map(value -> value.split(Pattern.quote(properties.getScopesValueSeparator())))
        .flatMap(Arrays::stream)
        .map(String::valueOf)
        .map(SimpleGrantedAuthority::new)
        .collect(Collectors.toSet());
  }

  /**
   * Gets username.
   *
   * @param source the source
   * @param parser the parser
   * @return the username
   */
  protected String getUsername(Jwt source, JsonPathJwtParser parser) {
    return Optional.ofNullable(properties.getNameJsonPath())
        .filter(jsonPath -> !jsonPath.isBlank())
        .map(jsonPath -> parser.read(jsonPath, String.class))
        .orElseGet(source::getSubject);
  }

  /**
   * Gets preferred username.
   *
   * @param source the source
   * @param parser the parser
   * @return the preferred username
   */
  protected String getPreferredUsername(Jwt source, JsonPathJwtParser parser) {
    return Optional.ofNullable(properties.getPreferredNameJsonPath())
        .filter(jsonPath -> !jsonPath.isBlank())
        .map(jsonPath -> parser.read(jsonPath, String.class))
        .orElseGet(source::getSubject);
  }

  /**
   * Gets first name.
   *
   * @param parser the parser
   * @return the first name
   */
  protected String getFirstName(JsonPathJwtParser parser) {
    return parser.read(properties.getFirstNameJsonPath(), String.class);
  }

  /**
   * Gets last name.
   *
   * @param parser the parser
   * @return the last name
   */
  protected String getLastName(JsonPathJwtParser parser) {
    return parser.read(properties.getLastNameJsonPath(), String.class);
  }

  /**
   * Gets email.
   *
   * @param parser the parser
   * @return the email
   */
  protected String getEmail(JsonPathJwtParser parser) {
    return parser.read(properties.getEmailJsonPath(), String.class);
  }

}
