/*
 * Copyright 2026-2027 the original author or authors.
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

package org.bremersee.spring.boot.autoconfigure.keycloak;

import org.bremersee.keycloak.api.webflux.AdminApi;
import reactivefeign.ReactiveFeign;

/**
 * The reactive decode-not-found keycloak admin api customizer.
 *
 * @author Christian Bremer
 */
public class ReactiveDecodeNotFoundKeycloakAdminApiCustomizer
    implements ReactiveKeycloakAdminApiCustomizer {

  /**
   * Instantiates a reactive new decode-not-found keycloak admin api customizer.
   */
  public ReactiveDecodeNotFoundKeycloakAdminApiCustomizer() {
    super();
  }

  @Override
  public void customize(ReactiveFeign.Builder<AdminApi> builder) {
    builder.decode404();
  }
}
