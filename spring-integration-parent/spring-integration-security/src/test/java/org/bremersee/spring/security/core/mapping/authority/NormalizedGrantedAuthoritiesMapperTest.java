package org.bremersee.spring.security.core.mapping.authority;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bremersee.spring.security.core.mapping.CaseTransformation;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

/**
 * The normalized groups mapper test.
 */
class NormalizedGrantedAuthoritiesMapperTest {

  /**
   * Map authorities.
   *
   * @param transformation the transformation
   */
  @ParameterizedTest
  @ValueSource(strings = {"TO_UPPER_CASE", "TO_LOWER_CASE"})
  void mapAuthorities(String transformation) {
    CaseTransformation caseTransformation = CaseTransformation.valueOf(transformation);
    NormalizedGrantedAuthoritiesMapper target = createTarget(caseTransformation);
    Collection<? extends GrantedAuthority> authorities = List.of(
        new SimpleGrantedAuthority("junit-developers"),
        new SimpleGrantedAuthority("junit-developers"),
        new SimpleGrantedAuthority("foo"));
    Collection<GrantedAuthority> actual = new ArrayList<>(target.mapAuthorities(authorities));
    if (CaseTransformation.TO_UPPER_CASE.equals(caseTransformation)) {
      assertThat(actual)
          .containsExactlyInAnyOrderElementsOf(Set.of(
              new SimpleGrantedAuthority("ROLE_JUNIT_DEVELOPERS"),
              new SimpleGrantedAuthority("ROLE_BAR"),
              new SimpleGrantedAuthority("ROLE_LDAP")));
    } else {
      assertThat(actual)
          .containsExactlyInAnyOrderElementsOf(Set.of(
              new SimpleGrantedAuthority("ROLE_junit_developers"),
              new SimpleGrantedAuthority("ROLE_bar"),
              new SimpleGrantedAuthority("ROLE_ldap")));
    }
  }

  private NormalizedGrantedAuthoritiesMapper createTarget(CaseTransformation caseTransformation) {
    return new NormalizedGrantedAuthoritiesMapper(
        "ROLE_",
        caseTransformation,
        List.of("ROLE_LDAP"),
        Map.of("foo", "ROLE_BAR"),
        Map.of("[-]", "_"));
  }
}