package com.example.restassured.tests.categories;

import org.junit.jupiter.api.Tag;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Test tags for categorizing and filtering tests.
 * Usage: mvn test -Dgroups="smoke" to run only smoke tests
 */
public final class TestTags {

  private TestTags() {}

  public static final String SMOKE = "smoke";
  public static final String REGRESSION = "regression";
  public static final String CONTRACT = "contract";
  public static final String CRUD = "crud";
  public static final String NEGATIVE = "negative";
  public static final String SLOW = "slow";
  public static final String INTEGRATION = "integration";

  @Target({ElementType.TYPE, ElementType.METHOD})
  @Retention(RetentionPolicy.RUNTIME)
  @Tag(SMOKE)
  public @interface Smoke {}

  @Target({ElementType.TYPE, ElementType.METHOD})
  @Retention(RetentionPolicy.RUNTIME)
  @Tag(REGRESSION)
  public @interface Regression {}

  @Target({ElementType.TYPE, ElementType.METHOD})
  @Retention(RetentionPolicy.RUNTIME)
  @Tag(CONTRACT)
  public @interface Contract {}

  @Target({ElementType.TYPE, ElementType.METHOD})
  @Retention(RetentionPolicy.RUNTIME)
  @Tag(CRUD)
  public @interface Crud {}

  @Target({ElementType.TYPE, ElementType.METHOD})
  @Retention(RetentionPolicy.RUNTIME)
  @Tag(NEGATIVE)
  public @interface Negative {}

  @Target({ElementType.TYPE, ElementType.METHOD})
  @Retention(RetentionPolicy.RUNTIME)
  @Tag(SLOW)
  public @interface Slow {}

  @Target({ElementType.TYPE, ElementType.METHOD})
  @Retention(RetentionPolicy.RUNTIME)
  @Tag(INTEGRATION)
  public @interface Integration {}
}
