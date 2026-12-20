# Bremersee agent guidelines

Guidelines for coding agents.

## Build

- Maven build, run from the repository root. Artifacts target Java 17.
- Scope builds to the module you touched: `mvn -pl <module> -am verify`. `<module>` is the module's directory path or `:<artifactId>`. `-am` also builds and tests the modules it depends on.
- Single test class: `mvn -pl <module> -am test -Dtest=<ClassName> -Dsurefire.failIfNoSpecifiedTests=false`.
- Integration tests start containers through Testcontainers and need Docker. Behavior without Docker varies by module. Report any skipped tests and treat a change with skipped integration tests as unverified.

## Code style

- Follow the conventions of the module being changed and match surrounding code. Do not reformat or refactor unrelated code.
- If the module contains an `AGENTS.md` file, read it before making any changes.
- Null-safety with JSpecify: use `org.jspecify.annotations.Nullable`, and give new packages a `package-info.java` with `@NullMarked`.
- New public classes have Javadoc with `@author` and `@since`.
- Check arguments with Spring's `Assert`.
- No `System.out`/`System.err` or `printStackTrace()` in production code.
- Add or update tests for any code change. Use AssertJ for assertions.
- Use static imports for Mockito methods (`mock`, `when`, `given`, `verify`, `any`).

## What enforces each rule

| Rule | Enforced by |
|---|---|
| Tests pass on JDK 17, 21 and 24 | CI |
| Integration tests run against real containers | CI fails when Docker is unavailable |
| Java formatting, import order, license header | Review |
| JSpecify `@Nullable`; new packages have a `package-info.java` with `@NullMarked` | Review |
| New public classes have Javadoc with `@author` and `@since` | Review |
| Arguments checked with Spring's `Assert` | Review |
| No `System.out`/`System.err` or `printStackTrace()` in production code | Review |
| Code changes come with tests; user-facing changes update the reference docs | Review |
| Static imports for Mockito methods | Review |

Check rules enforced only by review before finishing.
