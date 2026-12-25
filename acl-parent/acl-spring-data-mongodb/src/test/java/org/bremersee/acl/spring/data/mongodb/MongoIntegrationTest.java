/*
 * Copyright 2022-2026 the original author or authors.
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

package org.bremersee.acl.spring.data.mongodb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.assertj.core.api.SoftAssertions;
import org.assertj.core.api.junit.jupiter.SoftAssertionsExtension;
import org.bremersee.acl.AccessEvaluation;
import org.bremersee.acl.Acl;
import org.bremersee.acl.PermissionConstants;
import org.bremersee.acl.model.AccessControlEntryModifications;
import org.bremersee.acl.model.AccessControlListModifications;
import org.bremersee.acl.spring.data.mongodb.app.ExampleConfiguration;
import org.bremersee.acl.spring.data.mongodb.app.ExampleEntity;
import org.bremersee.acl.spring.data.mongodb.app.ExampleEntityRepository;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * The acl criteria and update builder integration test.
 *
 * @author Christian Bremer
 */
@Testcontainers
@SpringBootTest(
    classes = {ExampleConfiguration.class},
    webEnvironment = WebEnvironment.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ExtendWith(SoftAssertionsExtension.class)
class MongoIntegrationTest {

  /**
   * The constant mongoDBContainer.
   */
  @Container
  @ServiceConnection
  static MongoDBContainer mongoDBContainer = new MongoDBContainer(DockerImageName
      .parse("mongo:latest"));

  /**
   * The Mongo template.
   */
  @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
  @Autowired
  MongoTemplate mongoTemplate;

  /**
   * The repository.
   */
  @Autowired
  ExampleEntityRepository repository;

  /**
   * Index.
   */
  @Order(10)
  @Test
  void index() {
    AclIndexOperations aclIndexOperations = new AclIndexOperations(mongoTemplate);
    List<IndexInfo> actual = aclIndexOperations
        .getAclIndexInfo("acl-example-collection", ExampleEntity.ACL);
    assertThat(actual)
        .hasSize(PermissionConstants.getAll().size() * 3 + 1)
        .map(IndexInfo::getName)
        .allMatch(indexName -> indexName
            .startsWith(ExampleEntity.ACL + "." + Acl.OWNER) || indexName
            .startsWith(ExampleEntity.ACL + "." + Acl.ENTRIES + "."));
  }

  /**
   * Re index.
   */
  @Order(1000)
  @Test
  void reIndex() {
    AclIndexOperations aclIndexOperations = new AclIndexOperations(mongoTemplate);
    List<String> permissions = List.of(PermissionConstants.ADMINISTRATION);
    aclIndexOperations.createAclIndexes(
        "acl-example-collection",
        ExampleEntity.ACL,
        permissions,
        true);
    List<IndexInfo> actual = aclIndexOperations
        .getAclIndexInfo(ExampleEntity.class);
    assertThat(actual)
        .hasSize(4)
        .map(IndexInfo::getName)
        .allMatch(indexName -> indexName
            .startsWith(ExampleEntity.ACL + "." + Acl.OWNER) || indexName
            .startsWith(ExampleEntity.ACL
                + "." + Acl.ENTRIES + "." + PermissionConstants.ADMINISTRATION));
  }

  /**
   * Save and find.
   *
   * @param softly the softly
   */
  @Order(100)
  @Test
  void saveAndFind(SoftAssertions softly) {
    Acl acl = Acl.builder()
        .owner("junit")
        .addUsers(PermissionConstants.WRITE, List.of("james"))
        .addAuthorities(PermissionConstants.READ, List.of("ROLE_USER"))
        .addAuthorities(PermissionConstants.DELETE, List.of("cron"))
        .build();
    String content = UUID.randomUUID().toString();
    ExampleEntity entity = new ExampleEntity();
    entity.setAcl(acl);
    entity.setOtherContent(content);
    entity = repository.save(entity);

    ExampleEntity expected = new ExampleEntity();
    expected.setId(entity.getId());
    expected.setAcl(acl);
    expected.setOtherContent(content);

    Authentication anna = mock(Authentication.class);
    doReturn("anna")
        .when(anna)
        .getName();
    doReturn(List.of(new SimpleGrantedAuthority("ROLE_USER")))
        .when(anna)
        .getAuthorities();
    Optional<ExampleEntity> actual = repository.findByOtherContent(
        content,
        anna,
        AccessEvaluation.ANY_PERMISSION,
        List.of(PermissionConstants.READ));
    softly.assertThat(actual)
        .as("Anna can read, because she has role 'ROLE_USER'.")
        .hasValue(expected);

    Authentication max = mock(Authentication.class);
    doReturn("max")
        .when(max)
        .getName();
    doReturn(List.of(new SimpleGrantedAuthority("ROLE_GUEST")))
        .when(max)
        .getAuthorities();
    actual = repository.findByOtherContent(
        content,
        max,
        AccessEvaluation.ANY_PERMISSION,
        List.of(PermissionConstants.READ));
    softly.assertThat(actual)
        .as("Max can not read, because he has only role 'ROLE_GUEST'.")
        .isEmpty();

    Authentication james = mock(Authentication.class);
    doReturn("james")
        .when(james)
        .getName();
    doReturn(List.of(new SimpleGrantedAuthority("ROLE_USER")))
        .when(james)
        .getAuthorities();
    actual = repository.findByOtherContent(
        content,
        james,
        AccessEvaluation.ALL_PERMISSIONS,
        List.of(PermissionConstants.READ, PermissionConstants.WRITE));
    softly.assertThat(actual)
        .as("James can read and write, because he has role 'ROLE_USER' "
            + "and is user of permission 'write'.")
        .hasValue(expected);

    actual = repository.findByOtherContent(
        content,
        james,
        AccessEvaluation.ALL_PERMISSIONS,
        List.of(PermissionConstants.READ, PermissionConstants.WRITE, PermissionConstants.DELETE));
    softly.assertThat(actual)
        .as("James can not delete, because he is not in group 'cron'.")
        .isEmpty();

    Authentication auth2 = mock(Authentication.class);
    doReturn("")
        .when(auth2)
        .getName();
    doReturn(List.of(new SimpleGrantedAuthority("cron")))
        .when(auth2)
        .getAuthorities();
    actual = repository.findByOtherContent(
        content,
        auth2,
        AccessEvaluation.ALL_PERMISSIONS,
        List.of(PermissionConstants.DELETE));
    softly.assertThat(actual)
        .as("Cron can delete, it's member of group 'cron'.")
        .hasValue(expected);

    Authentication auth3 = mock(Authentication.class);
    doReturn("junit")
        .when(auth3)
        .getName();
    doReturn(List.of())
        .when(auth3)
        .getAuthorities();
    actual = repository.findByOtherContent(
        content,
        auth3,
        AccessEvaluation.ALL_PERMISSIONS,
        PermissionConstants.getAll());
    softly.assertThat(actual)
        .as("Junit can do everything, because it is the owner.")
        .hasValue(expected);
  }

  /**
   * Modify acl.
   *
   * @param softly the softly
   */
  @Order(110)
  @Test
  void modifyAcl(SoftAssertions softly) {
    Acl acl = Acl.builder()
        .owner("junit")
        .addUsers(PermissionConstants.WRITE, List.of("james"))
        .addAuthorities(PermissionConstants.READ, List.of("ROLE_USER"))
        .addAuthorities(PermissionConstants.DELETE, List.of("cron"))
        .addUsers(PermissionConstants.ADMINISTRATION, List.of("anna"))
        .build();
    String content = UUID.randomUUID().toString();
    ExampleEntity entity = new ExampleEntity();
    entity.setAcl(acl);
    entity.setOtherContent(content);
    entity = repository.save(entity);

    AccessControlListModifications modifications = AccessControlListModifications.builder()
        .modifications(List.of(
            AccessControlEntryModifications.builder()
                .permission(PermissionConstants.WRITE)
                .addRemoveUsers("james", "not_exists")
                .addAddUsers("anna", "stephen")
                .build(),
            AccessControlEntryModifications.builder()
                .permission(PermissionConstants.READ)
                .guest(true)
                .addRemoveAuthority("ROLE_USER")
                .build(),
            AccessControlEntryModifications.builder()
                .permission(PermissionConstants.DELETE)
                .addAddAuthorities("net", "dev", "cron")
                .build()
        ))
        .build();

    Acl expectedAcl = Acl.builder()
        .owner("junit")
        .addUsers(PermissionConstants.WRITE, List.of("anna", "stephen"))
        .guest(PermissionConstants.READ, true)
        .addAuthorities(PermissionConstants.READ, List.of())
        .addAuthorities(PermissionConstants.DELETE, List.of("cron", "dev", "net"))
        .addUsers(PermissionConstants.ADMINISTRATION, List.of("anna"))
        .build();

    Authentication auth = mock(Authentication.class);
    doReturn("anna")
        .when(auth)
        .getName();
    doReturn(List.of())
        .when(auth)
        .getAuthorities();
    softly
        .assertThat(acl
            .modify(
                modifications,
                auth,
                AccessEvaluation.ANY_PERMISSION,
                List.of(PermissionConstants.ADMINISTRATION)))
        .hasValue(expectedAcl);

    ExampleEntity expected = new ExampleEntity();
    expected.setId(entity.getId());
    expected.setAcl(expectedAcl);
    expected.setOtherContent(content);

    Optional<ExampleEntity> actual = repository.modifyAclByOtherContent(
        content,
        auth,
        modifications);

    softly.assertThat(actual)
        .hasValue(expected);
  }

  /**
   * Replace acl.
   *
   * @param softly the softly
   */
  @Order(120)
  @Test
  void replaceAcl(SoftAssertions softly) {
    Acl acl = Acl.builder()
        .owner("junit")
        .addUsers(PermissionConstants.WRITE, List.of("james"))
        .addAuthorities(PermissionConstants.READ, List.of("ROLE_USER"))
        .addAuthorities(PermissionConstants.DELETE, List.of("cron"))
        .build();
    String content = UUID.randomUUID().toString();
    ExampleEntity entity = new ExampleEntity();
    entity.setAcl(acl);
    entity.setOtherContent(content);
    entity = repository.save(entity);

    Acl expectedAcl = Acl.builder().from(acl)
        .addPermissions(PermissionConstants.getAll())
        .build();

    ExampleEntity expected = new ExampleEntity();
    expected.setId(entity.getId());
    expected.setAcl(expectedAcl);
    expected.setOtherContent(content);

    Optional<ExampleEntity> actual = repository.replaceAclByOtherContent(content, expectedAcl);
    softly.assertThat(actual)
        .hasValue(expected);

    expected.setAcl(Acl.builder().build());
    actual = repository.replaceAclByOtherContent(content, null);
    softly.assertThat(actual)
        .hasValue(expected);
    softly.assertThat(actual)
        .hasValue(expected);
  }

  /**
   * Change owner.
   *
   * @param softly the softly
   */
  @Order(130)
  @Test
  void changeOwner(SoftAssertions softly) {
    Acl acl = Acl.builder()
        .owner("junit")
        .addUsers(PermissionConstants.WRITE, List.of("james"))
        .addAuthorities(PermissionConstants.READ, List.of("ROLE_USER"))
        .addAuthorities(PermissionConstants.DELETE, List.of("cron"))
        .build();
    String content = UUID.randomUUID().toString();
    ExampleEntity entity = new ExampleEntity();
    entity.setAcl(acl);
    entity.setOtherContent(content);
    entity = repository.save(entity);

    Acl expectedAcl = Acl.builder().from(acl)
        .owner("java")
        .build();

    ExampleEntity expected = new ExampleEntity();
    expected.setId(entity.getId());
    expected.setAcl(expectedAcl);
    expected.setOtherContent(content);

    Authentication auth = mock(Authentication.class);
    doReturn("junit")
        .when(auth)
        .getName();
    doReturn(List.of())
        .when(auth)
        .getAuthorities();
    Optional<ExampleEntity> actual = repository.changeOwnerByOtherContent(
        content,
        auth,
        "java");
    softly.assertThat(actual)
        .hasValue(expected);

    Authentication auth0 = mock(Authentication.class);
    doReturn("someone")
        .when(auth0)
        .getName();
    doReturn(List.of())
        .when(auth0)
        .getAuthorities();
    actual = repository.changeOwnerByOtherContent(
        content,
        auth,
        "swift");
    softly.assertThat(actual)
        .isEmpty();
  }

}
