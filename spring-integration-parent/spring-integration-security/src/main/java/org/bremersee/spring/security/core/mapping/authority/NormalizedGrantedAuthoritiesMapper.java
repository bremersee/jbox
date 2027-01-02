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

package org.bremersee.spring.security.core.mapping.authority;

import static java.util.Objects.isNull;
import static java.util.Objects.requireNonNullElse;
import static org.springframework.util.ObjectUtils.isEmpty;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.bremersee.spring.security.core.mapping.CaseTransformation;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.util.Assert;

/**
 * The normalized mapper of granted authorities.
 *
 * <p>The order of normalization is:
 * <ol>
 *   <li>Adding default authorities</li>
 *   <li>Replacing exact matches (case-insensitive)</li>
 *   <li>Replacing regex matches (case-insensitive)</li>
 *   <li>Doing case transformation</li>
 *   <li>Adding prefix</li>
 * </ol>
 *
 * @author Christian Bremer
 */
public class NormalizedGrantedAuthoritiesMapper implements GrantedAuthoritiesMapper {

  private static final Log LOGGER = LogFactory.getLog(NormalizedGrantedAuthoritiesMapper.class);

  private final String authorityPrefix;

  private final Set<String> defaultAuthorities;

  private final Map<String, String> exactReplacements;

  private final Map<String, String> regexReplacements;

  private final CaseTransformation caseTransformation;

  /**
   * Instantiates a new normalized granted authorities mapper.
   *
   * @param authorityPrefix the authority prefix
   * @param caseTransformation the authority case transformation
   * @param defaultAuthorities the default authorities
   * @param exactReplacements the authority mapping
   * @param regexReplacements the authority string replacements
   */
  public NormalizedGrantedAuthoritiesMapper(
      String authorityPrefix,
      CaseTransformation caseTransformation,
      List<String> defaultAuthorities,
      Map<String, String> exactReplacements,
      Map<String, String> regexReplacements) {

    this.authorityPrefix = requireNonNullElse(authorityPrefix, "");
    this.defaultAuthorities = isNull(defaultAuthorities)
        ? Set.of()
        : new LinkedHashSet<>(defaultAuthorities);
    this.exactReplacements = isNull(exactReplacements)
        ? Map.of()
        : exactReplacements;
    this.regexReplacements = isNull(regexReplacements)
        ? Map.of()
        : regexReplacements;
    this.caseTransformation = requireNonNullElse(caseTransformation, CaseTransformation.NONE);
  }

  @Override
  public @NonNull Collection<GrantedAuthority> mapAuthorities(
      @NonNull Collection<? extends GrantedAuthority> authorities) {

    Stream<String> givenTargets = Stream.ofNullable(authorities)
        .flatMap(Collection::stream)
        .map(GrantedAuthority::getAuthority);
    return Stream.concat(defaultAuthorities.stream(), givenTargets)
        .filter(authority -> !isEmpty(authority))
        .map(this::normalize)
        .collect(Collectors.toSet());
  }

  private GrantedAuthority normalize(String source) {
    Assert.hasText(source, "Source must be present.");
    String value = Stream.ofNullable(exactReplacements)
        .flatMap(m -> m.entrySet().stream())
        .filter(e -> source.equalsIgnoreCase(e.getKey()))
        .findFirst()
        .map(Entry::getValue)
        .orElse(source);
    for (Entry<String, String> replacement : regexReplacements.entrySet()) {
      value = Pattern
          .compile(replacement.getKey(), Pattern.CASE_INSENSITIVE)
          .matcher(value)
          .replaceAll(replacement.getValue());
    }
    value = switch (caseTransformation) {
      case TO_LOWER_CASE -> value.toLowerCase();
      case TO_UPPER_CASE -> value.toUpperCase();
      case NONE -> value;
    };
    if (!isEmpty(authorityPrefix) && !value.startsWith(authorityPrefix)) {
      if (value.toLowerCase().startsWith(authorityPrefix.toLowerCase())) {
        value = value.substring(authorityPrefix.length());
      }
      value = authorityPrefix + value;
    }
    if (LOGGER.isDebugEnabled()) {
      LOGGER.debug(String.format("Normalized authority '%s' to '%s'", source, value));
    }
    return new SimpleGrantedAuthority(value);
  }

}
