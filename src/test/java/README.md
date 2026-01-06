# Masking Starter - Unit Tests

## Overview
This test suite provides comprehensive coverage (100%) for the masking-starter library, which provides data masking functionality for sensitive fields in Java applications.

## Test Structure

### 1. Strategy Pattern Tests
- **FullMaskStrategyTest**: Tests complete masking of all characters
- **PartialRightMaskStrategyTest**: Tests keeping prefix and masking suffix
- **PartialLeftMaskStrategyTest**: Tests masking prefix and keeping suffix  
- **PartialMiddleMaskStrategyTest**: Tests keeping prefix and suffix, masking middle
- **MaskStrategyFactoryTest**: Tests strategy factory pattern implementation

### 2. Core Component Tests
- **ConfigTest**: Tests configuration record and factory method
- **SensitiveDataSerializerTest**: Tests Jackson serializer integration
- **SensitiveFieldMaskingIntrospectorTest**: Tests Jackson annotation introspector

### 3. Annotation Resolver Tests
- **DirectAnnotationResolverTest**: Tests direct annotation resolution
- **RecordComponentResolverTest**: Tests Java record component annotation resolution
- **FieldHierarchyResolverTest**: Tests field hierarchy traversal for annotations
- **CompositeResolverTest**: Tests composite resolver chain pattern
- **CachingResolverTest**: Tests caching layer for performance

### 4. Feign Integration Tests  
- **AbstractLoggingEncoderTest**: Tests base encoder logging functionality
- **AbstractLoggingDecoderTest**: Tests base decoder logging functionality
- **DefaultMaskingEncoderTest**: Tests request body masking in logs
- **DefaultMaskingDecoderTest**: Tests response body masking in logs

### 5. Configuration Tests
- **JacksonConfigurationTest**: Tests Jackson ObjectMapper configuration
- **MaskingFeignAutoConfigurationTest**: Tests Spring Boot auto-configuration
- **MaskingFeignPropertiesTest**: Tests configuration properties

### 6. Integration Tests
- **MaskingStarterIntegrationTest**: End-to-end integration tests covering:
  - POJO masking
  - Java Record masking
  - Inheritance masking
  - Custom mask characters
  - Fixed mask lengths
  - Deserialization (no masking)
  - Edge cases (null, empty, single character)

## Running Tests

### Run all tests
```bash
./gradlew :masking-starter:test
```

### Run with coverage report
```bash
./gradlew :masking-starter:test jacocoTestReport
```

### View coverage report
```bash
open masking-starter/build/reports/jacoco/test/html/index.html
```

## Test Coverage Goals

- **Line Coverage**: 100%
- **Branch Coverage**: 100%
- **Method Coverage**: 100%
- **Class Coverage**: 100%

## Key Test Scenarios

### Masking Strategies
- ✅ Full masking with default and custom characters
- ✅ Partial masking (left, right, middle)
- ✅ Fixed-length masking
- ✅ Null and empty string handling
- ✅ Edge cases (very short strings, single characters)

### Annotation Resolution
- ✅ Direct field annotations
- ✅ Record component annotations
- ✅ Inherited field annotations (class hierarchy)
- ✅ Classic getters (getXxx, isXxx)
- ✅ Fluent accessors (field name as method name)
- ✅ Caching for performance

### Jackson Integration
- ✅ Serialization with masking
- ✅ Deserialization without masking
- ✅ Round-trip (deserialize → modify → serialize)
- ✅ POJOs, Records, and Inheritance

### Feign Integration
- ✅ Request body logging with masking
- ✅ Response body logging with masking
- ✅ Exception handling
- ✅ JSON content-type detection
- ✅ Max log character limits

## Dependencies

Test dependencies are managed in `build.gradle`:
- JUnit 5 (Jupiter)
- Mockito 5
- AssertJ 3
- Spring Boot Test

## Best Practices

1. **Isolation**: Each test is independent and doesn't rely on other tests
2. **Naming**: Test names clearly describe what is being tested
3. **AAA Pattern**: Arrange-Act-Assert structure in all tests
4. **Edge Cases**: Comprehensive edge case coverage
5. **Mocking**: Strategic use of mocks for external dependencies
6. **Integration**: Full integration tests for end-to-end scenarios

## Continuous Integration

These tests run automatically on:
- Pull request creation
- Commits to main branch
- Manual workflow triggers

Coverage reports are uploaded to SonarQube for quality analysis.
