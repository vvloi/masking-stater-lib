# 🔒 Masking Starter

![Java 21](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.2-green?style=flat-square&logo=springboot)
![License](https://img.shields.io/badge/License-Apache%202.0-blue?style=flat-square)
[![](https://jitpack.io/v/YOUR_USERNAME/masking-starter.svg)](https://jitpack.io/#YOUR_USERNAME/masking-starter)

> **Log everything, leak nothing.** 🛡️

A Spring Boot Starter that **automatically masks sensitive PII data** (passwords, emails, SSNs, credit cards, etc.) in HTTP Request/Response JSON logs. Achieve **GDPR/PCI-DSS compliance** with a single annotation.

---

## ✨ Features

- 🎯 **Zero Configuration** - Works out of the box with Spring Boot auto-configuration
- 🏷️ **Annotation-Based** - Simply annotate fields with `@SensitiveData`
- 🔧 **Flexible Masking Strategies** - Full, Partial (Left/Right/Middle) masking
- 📝 **Request & Response Logging** - Masks data in both directions via `ControllerAdvice`
- 🌐 **Feign Client Support** - Built-in integration for OpenFeign HTTP clients
- ⚡ **High Performance** - Caching resolver for annotation lookups

---

## 🚀 Installation

### Gradle (JitPack)

Add JitPack repository and the dependency to your `build.gradle`:

```groovy
repositories {
    mavenCentral()
    maven { url 'https://jitpack.io' }
}

dependencies {
    implementation 'com.github.YOUR_USERNAME:masking-starter:v1.0.0'
}
```

### Maven (JitPack)

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.YOUR_USERNAME</groupId>
    <artifactId>masking-starter</artifactId>
    <version>v1.0.0</version>
</dependency>
```

> 📝 **Note:** Replace `YOUR_USERNAME` with the GitHub username and `v1.0.0` with the [latest release tag](https://github.com/YOUR_USERNAME/masking-starter/releases).

---

## ⚡ Quick Start

### Step 1: Add the Dependency

See [Installation](#-installation) above.

### Step 2: Annotate Your DTO

```java
import com.preschool.maskingstarter.annotation.SensitiveData;
import com.preschool.maskingstarter.enumeration.MaskType;

public class UserDto {

    private String username;

    @SensitiveData(maskType = MaskType.FULL)
    private String password;

    @SensitiveData(maskType = MaskType.PARTIAL_RIGHT, visiblePrefixLength = 3)
    private String email;

    @SensitiveData(maskType = MaskType.PARTIAL_LEFT, visibleSuffixLength = 4)
    private String phoneNumber;

    @SensitiveData(maskType = MaskType.PARTIAL_MIDDLE, visiblePrefixLength = 3, visibleSuffixLength = 4)
    private String ssn;

    // getters & setters
}
```

### Step 3: Use It in Your Controller

```java
@RestController
@RequestMapping("/api")
public class UserController {

    @PostMapping("/users")
    public ResponseEntity<UserDto> createUser(@RequestBody UserDto user) {
        // Your business logic here
        return ResponseEntity.ok(user);
    }
}
```

**That's it!** 🎉 The library automatically masks sensitive fields in your logs.

---

## 📸 Demo

### Before (Without Masking) ❌

```json
{
  "username": "john_doe",
  "password": "SuperSecret123!",
  "email": "john.doe@example.com",
  "phoneNumber": "+1-555-123-4567",
  "ssn": "123-45-6789"
}
```

### After (With Masking) ✅

```
DEBUG - Request [POST /api/users]
DEBUG - masked-body={
  "username": "john_doe",
  "password": "***************",
  "email": "joh*****************",
  "phoneNumber": "***********4567",
  "ssn": "123****6789"
}
```

---

## 🎭 Masking Strategies

| Strategy | Description | Example Input | Example Output |
|----------|-------------|---------------|----------------|
| `FULL` | Masks all characters | `secret123` | `*********` |
| `PARTIAL_RIGHT` | Keeps prefix, masks rest | `john@email.com` | `joh************` |
| `PARTIAL_LEFT` | Masks prefix, keeps suffix | `+1-555-1234` | `*******1234` |
| `PARTIAL_MIDDLE` | Keeps prefix & suffix | `123-45-6789` | `123****6789` |

---

## 🔧 Annotation Options

```java
@SensitiveData(
    maskType = MaskType.PARTIAL_MIDDLE,  // Masking strategy
    visiblePrefixLength = 4,              // Characters to keep at start
    visibleSuffixLength = 4,              // Characters to keep at end
    maskChar = "*",                       // Character used for masking
    maskLength = 0                        // Fixed mask length (0 = auto)
)
private String creditCard;
```

---

## ⚙️ Configuration

### Web Advice (Request/Response Logging)

```yaml
# application.yml
masking:
  web:
    advice-enabled: true  # Enable/disable request & response body logging (default: true)

application:
  masking:
    ignore-url: /health,/actuator/**  # URLs to skip masking
```

### Feign Client Integration

```yaml
# application.yml
masking:
  feign:
    encoder-enabled: true      # Mask outgoing request bodies
    decoder-enabled: true      # Mask incoming response bodies
    error-decoder-enabled: true
    max-log-chars: 1024        # Max characters to log
```

---

## 🏗️ Supported Use Cases

- ✅ POJOs with standard getters/setters
- ✅ Java Records
- ✅ Lombok `@Data` classes
- ✅ Inheritance (parent class fields)
- ✅ Nested objects
- ✅ Collections containing sensitive objects

---

## 📦 Module Structure

```
masking-starter/
├── annotation/
│   └── SensitiveData.java          # Main annotation
├── enumeration/
│   └── MaskType.java               # Masking strategies enum
├── config/
│   ├── JacksonConfiguration.java   # ObjectMapper setup
│   ├── MaskingWebAutoConfiguration.java
│   └── MaskingFeignAutoConfiguration.java
├── advice/
│   ├── MaskingRequestAdvice.java   # Request body logging
│   └── MaskingResponseAdvice.java  # Response body logging
└── maskingstrategy/
    ├── FullMaskStrategy.java
    ├── PartialLeftMaskStrategy.java
    ├── PartialRightMaskStrategy.java
    └── PartialMiddleMaskStrategy.java
```

---

## 🧪 Testing

Run the test suite:

```bash
./gradlew test
```

Generate coverage report:

```bash
./gradlew test jacocoTestReport
```

---

## 🤝 Contributing

Contributions are welcome! Here's how you can help:

1. 🍴 Fork the repository
2. 🌿 Create a feature branch (`git checkout -b feature/amazing-feature`)
3. 💾 Commit your changes (`git commit -m 'Add amazing feature'`)
4. 📤 Push to the branch (`git push origin feature/amazing-feature`)
5. 🔃 Open a Pull Request

Please ensure your PR:
- Includes tests for new functionality
- Follows existing code style
- Updates documentation if needed

---

## 📄 License

This project is licensed under the **Apache License 2.0** - see the [LICENSE](LICENSE) file for details.

---

## 🙏 Acknowledgments

- Spring Boot team for the excellent auto-configuration framework
- Jackson project for powerful JSON processing

---

<p align="center">
  Made with ❤️ for developers who care about security
</p>