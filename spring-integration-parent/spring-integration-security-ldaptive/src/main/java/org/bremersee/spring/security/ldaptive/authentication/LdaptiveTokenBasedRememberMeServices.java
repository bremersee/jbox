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

package org.bremersee.spring.security.ldaptive.authentication;

import jakarta.servlet.http.HttpServletRequest;
import org.bremersee.spring.security.core.NormalizedAuthenticationSettings;
import org.bremersee.spring.security.ldaptive.userdetails.LdaptiveUserDetails;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;

/**
 * The ldaptive token based remember-me services.
 *
 * @author Christian Bremer
 */
@NullMarked
public class LdaptiveTokenBasedRememberMeServices extends TokenBasedRememberMeServices
    implements LdaptiveRememberMeServices {

  private final NormalizedAuthenticationSettings authenticationSettings;

  /**
   * Instantiates new ldaptive token based remember-me services.
   *
   * @param key the key
   * @param authenticationManager the authentication manager
   */
  public LdaptiveTokenBasedRememberMeServices(
      String key,
      LdaptiveAuthenticationManager authenticationManager) {
    super(key, authenticationManager.getUserDetailsService());
    this.authenticationSettings = authenticationManager.getAuthenticationSettings();
  }

  @Override
  public UserDetailsService getUserDetailsService() {
    return super.getUserDetailsService();
  }

  @Override
  protected Authentication createSuccessfulAuthentication(
      HttpServletRequest request, UserDetails user) {
    if (user instanceof LdaptiveUserDetails ldaptiveUser) {
      return new LdaptiveRememberMeAuthenticationToken(
          getKey(),
          new LdaptiveAuthenticationToken(ldaptiveUser, authenticationSettings));
    }
    return super.createSuccessfulAuthentication(request, user);
  }

}
