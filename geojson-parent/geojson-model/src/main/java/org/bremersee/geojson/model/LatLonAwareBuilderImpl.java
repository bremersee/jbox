/*
 * Copyright 2018-2027 the original author or authors.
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

package org.bremersee.geojson.model;

import java.math.BigDecimal;
import org.bremersee.geojson.model.LatLonAware.Builder;

/**
 * The lat-lon-builder implementation.
 *
 * @author Christian Bremer
 */
class LatLonAwareBuilderImpl implements Builder {

  private BigDecimal latitude;

  private BigDecimal longitude;

  /**
   * Instantiates a new lat-lon-builder.
   */
  LatLonAwareBuilderImpl() {
    super();
  }

  @Override
  public Builder from(LatLonAware latLonAware) {
    if (latLonAware != null) {
      latitude = latLonAware.getLatitude();
      longitude = latLonAware.getLongitude();
    }
    return this;
  }

  @Override
  public Builder latitude(BigDecimal latitude) {
    this.latitude = latitude;
    return this;
  }

  @Override
  public Builder latitude(double latitude) {
    this.latitude = BigDecimal.valueOf(latitude);
    return this;
  }

  @Override
  public Builder longitude(BigDecimal longitude) {
    this.longitude = longitude;
    return this;
  }

  @Override
  public Builder longitude(double longitude) {
    this.longitude = BigDecimal.valueOf(longitude);
    return this;
  }

  @Override
  public LatLonAware build() {
    return new LatLon(latitude, longitude);
  }
}
