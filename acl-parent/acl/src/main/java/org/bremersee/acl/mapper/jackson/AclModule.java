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

package org.bremersee.acl.mapper.jackson;

import java.io.Serial;
import java.util.Map;
import java.util.regex.Pattern;
import org.bremersee.acl.Acl;
import org.bremersee.acl.mapper.AclMapper;
import tools.jackson.core.Version;
import tools.jackson.databind.module.SimpleDeserializers;
import tools.jackson.databind.module.SimpleModule;

/**
 * The acl module.
 *
 * @author Christian Bremer
 */
public class AclModule extends SimpleModule {

  @Serial
  private static final long serialVersionUID = 1L;

  private static final String VERSION = "6.2.3-SNAPSHOT";

  /**
   * The constant TYPE_ID.
   */
  public static final String TYPE_ID = AclModule.class.getName();

  /**
   * Instantiates a new acl module.
   */
  public AclModule() {
    this(null);
  }

  /**
   * Instantiates a new acl module.
   *
   * @param aclMapper the acl mapper
   */
  public AclModule(AclMapper<Acl> aclMapper) {
    super(TYPE_ID, getVersion());
    setDeserializers(new SimpleDeserializers(Map.of(Acl.class, new AclDeserializer(aclMapper))));
    addSerializer(Acl.class, new AclSerializer(aclMapper));
  }

  private static Version getVersion(String version) {
    try {
      String snapshotInfo;
      int i = version.indexOf('-');
      if (i > 0) {
        snapshotInfo = version.substring(i + 1);
      } else {
        snapshotInfo = null;
        i = version.length();
      }
      String[] a = version.substring(0, i).split(Pattern.quote("."));
      int major = Integer.parseInt(a[0]);
      int minor = Integer.parseInt(a[1]);
      int patchLevel = Integer.parseInt(a[2]);
      return new Version(major, minor, patchLevel, snapshotInfo, "org.bremersee", "acl");

    } catch (RuntimeException e) {
      return getVersion(VERSION);
    }
  }

  private static Version getVersion() {
    String version = AclModule.class.getPackage().getImplementationVersion();
    return getVersion(version);
  }

}
