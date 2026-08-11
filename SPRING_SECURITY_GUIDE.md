# Spring Security Reference Guide

A self-contained reference for bootstrapping Spring Security in a new Spring Boot project, distilled from the working `Hello Spring Security` project. Each file in this codebase is reproduced below with its path, followed by a walkthrough of how the pieces fit together and a checklist for adapting it to a new project.

---

## 1. Tech Stack

| Item | Version / Detail |
| --- | --- |
| Spring Boot | 4.0.0 (`spring-boot-starter-parent`) |
| Java | 25 |
| Spring Security | `spring-boot-starter-security` (managed by Boot) |
| Template engine | Thymeleaf + `thymeleaf-extras-springsecurity6` |
| Persistence | None — in-memory `ArrayList<User>` |
| Build tool | Maven |
| Utilities | Lombok |

---

## 2. Project Structure

```
Hello Spring Security/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/bd/edu/seu/ssb/
    │   │   ├── SpringSecurityBasicApplication.java
    │   │   ├── SecurityConfiguration.java
    │   │   ├── CustomAuthenticationProvider.java
    │   │   ├── User.java
    │   │   ├── UserService.java
    │   │   └── WebController.java
    │   └── resources/
    │       ├── application.properties
    │       └── templates/
    │           ├── home.html
    │           ├── signin.html
    │           ├── signup.html
    │           ├── user.html
    │           └── admin.html
    └── test/
        └── java/bd/edu/seu/ssb/
            └── SpringSecurityBasicApplicationTests.java
```

---

## 3. How Spring Security Is Wired (Walkthrough)

### 3.1 `SecurityFilterChain` — the heart of the config

`SecurityConfiguration#filterChain(HttpSecurity)` is the single modern entry point (replaces the deprecated `WebSecurityConfigurerAdapter`). It does three things:

1. **URL authorization** — matchers ordered from most specific to least specific. Public assets (`/css/**`, `/images/**`, etc.) and the auth pages (`/signup`, `/signin`) are `permitAll()`. `/user` requires `ROLE_USER`, `/admin` requires `ROLE_ADMIN`, `/profile` accepts either. Granular authorities (`CREATE_USER`, `UPDATE_USER`) gate specific endpoints. Anything else just needs an authenticated principal.
2. **Form login** — points at a custom Thymeleaf page at `/signin`, reads `email` instead of the default `username`, redirects failures to `/signin?error=true`, and redirects successful logins to `/`.
3. **Logout** — invalidates the HTTP session, clears the `SecurityContext`, deletes the `JSESSIONID` cookie, and bounces back to `/signin?logout=true`.

### 3.2 `CustomAuthenticationProvider`

Spring Security's filter chain doesn't know how to load your users out of the box; it delegates to one or more `AuthenticationProvider`s. This project registers a custom one (`CustomAuthenticationProvider`) that:

- Pulls email + password off the `Authentication` request.
- Asks `UserService.findByEmail(email)` for the user record.
- Verifies the submitted password against the BCrypt hash stored on the user.
- Maps each role string into a `SimpleGrantedAuthority` and returns a fully authenticated `UsernamePasswordAuthenticationToken`.

Because `CustomAuthenticationProvider.supports(...)` returns true for `UsernamePasswordAuthenticationToken`, the default `DaoAuthenticationProvider` is effectively bypassed for form login. (If you keep both, Spring tries each provider in turn.)

### 3.3 Roles vs. authorities — the `ROLE_` rule

`hasRole('USER')` checks for an authority named `ROLE_USER`. `hasAuthority('CREATE_USER')` checks for that exact string. The `User.roles` list is populated with values like `ROLE_USER` / `ROLE_ADMIN` / `CREATE_USER` (see the signup form), and `SimpleGrantedAuthority::new` wraps them verbatim.

### 3.4 `UserService` — in-memory user store

`UserService` holds a `private static List<User> users = new ArrayList<>()`. Anything you sign up lives in process memory only and is gone on restart. For a new project this is the first thing to replace (see §5).

### 3.5 Password encoding

`SecurityConfiguration#passwordEncoder()` exposes a `BCryptPasswordEncoder` bean. `WebController#signup` calls `passwordEncoder.encode(password)` before storing, and `CustomAuthenticationProvider` calls `passwordEncoder.matches(submitted, stored)` to verify. Never store raw passwords.

### 3.6 Thymeleaf integration

The HTML templates declare `xmlns:sec="http://www.thymeleaf.org/extras/spring-security"` so they can use `sec:authentication="name"` / `"authorities"` to show the current principal, and `sec:authorize="hasRole('ADMIN')"` to gate blocks of markup. The `/logout` form posts directly to the default logout endpoint — no controller code required.

### 3.7 Custom login form fields

The default Spring Security login expects `username` + `password`. This project renames the username field to `email`:

```java
.usernameParameter("email")
.passwordParameter("password")
```

The HTML `<input name="email">` must match. Same trick lets you use any identifier (mobile number, employee ID, etc.) without writing a custom filter.

---

## 4. File-by-File Code

### pom.xml (relevant dependencies only)

```xml
<properties>
    <java.version>25</java.version>
</properties>

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-thymeleaf</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-devtools</artifactId>
        <scope>runtime</scope>
        <optional>true</optional>
    </dependency>
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.security</groupId>
        <artifactId>spring-security-test</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.thymeleaf.extras</groupId>
        <artifactId>thymeleaf-extras-springsecurity6</artifactId>
    </dependency>
</dependencies>
```

### src/main/resources/application.properties

```properties
spring.application.name=Spring Security Basic
server.port=9091
server.address=0.0.0.0

server.servlet.session.timeout=1m
```

### src/main/java/bd/edu/seu/ssb/SpringSecurityBasicApplication.java

```java
package bd.edu.seu.ssb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringSecurityBasicApplication {
    public static void main(String[] args) {
        SpringApplication.run(SpringSecurityBasicApplication.class, args);
    }
}
```

### src/main/java/bd/edu/seu/ssb/SecurityConfiguration.java

```java
package bd.edu.seu.ssb;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(authorizeRequests -> authorizeRequests
                        .requestMatchers("/css/**", "/scss/**", "/images/**", "/libs/**", "/js/**").permitAll()
                        .requestMatchers("/signup", "/signin").permitAll()
                        .requestMatchers("/user").hasRole("USER")    // Allow only USER
                        .requestMatchers("/admin").hasRole("ADMIN")  // Allow only ADMIN
                        .requestMatchers("/profile").hasAnyRole("ADMIN", "USER")  // Allow only ADMIN

                        .requestMatchers("/user/create") .hasAuthority("CREATE_USER")
                        .requestMatchers("/admin/update").hasAuthority("UPDATE_USER")

                        .anyRequest().authenticated() // Allow all authenticated users for other routes
                )
                .formLogin(form -> form
                        .loginPage("/signin")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .failureUrl("/signin?error=true")
                        .defaultSuccessUrl("/", true) // Redirect to /home on successful login
                )
                .logout(config -> config
                        .logoutSuccessUrl("/signin?logout=true") // Redirect to login page after logout
                        .invalidateHttpSession(true) // Invalidate session after logout
                        .clearAuthentication(true) // Clear authentication
                        .deleteCookies("JSESSIONID") // Delete session cookie
                        .permitAll()
                )
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Secure password storage
    }
}
```

### src/main/java/bd/edu/seu/ssb/CustomAuthenticationProvider.java

```java
package bd.edu.seu.ssb;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationProvider implements AuthenticationProvider {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String email = authentication.getName();
        String password = authentication.getCredentials().toString();

        User user = userService.findByEmail(email);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new UsernameNotFoundException("Invalid email or password");
        }

        List<GrantedAuthority> authorities = user.getRoles().stream()
                                                .map(SimpleGrantedAuthority::new)
                                                .collect(Collectors.toList());

        System.out.println("User roles: " + user.getRoles());  // Make sure the user has roles assigned

        // Return an authenticated token with roles if needed
        return new UsernamePasswordAuthenticationToken(email, null, authorities);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
```

### src/main/java/bd/edu/seu/ssb/User.java

```java
package bd.edu.seu.ssb;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String name;
    private String email;
    private String password;
    private List<String> roles = new ArrayList<>();
}
```

### src/main/java/bd/edu/seu/ssb/UserService.java

```java
package bd.edu.seu.ssb;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {
    private static List<User> users = new ArrayList<>();

    public void signup(User user) {
        users.add(user);
        IO.println("User signed up: " + user.getEmail());
    }

    public User login(String email, String password) {
        for (User user : users) {
            if (user.getEmail().equals(email) && user.getPassword().equals(password)) {
                IO.println("User logged in: " + user.getEmail());
                return user;
            }
        }

        return null;
    }

    public User findByEmail(String email) {
        for (User user : users) {
            if (user.getEmail().equals(email)) {
                return user;
            }
        }
        return null;
    }
}
```

### src/main/java/bd/edu/seu/ssb/WebController.java

```java
package bd.edu.seu.ssb;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class WebController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/")
    public String homePage() {
        return "home";
    }

    @GetMapping("/signup")
    public String signupPage() {
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String role,
            @RequestParam String password) {

        User user = new User();
        user.setName(name);
        user.setEmail(email);

        // Password encrypt
        user.setPassword(passwordEncoder.encode(password));

        // Example role
        user.getRoles().add(role);

        userService.signup(user);

        return "redirect:/signin";
    }

    @GetMapping("/signin")
    public String signinPage() {
        return "signin";
    }

    @GetMapping("/user")
    public String userPage() {
        return "user";
    }

    @GetMapping("/admin")
    public String adminPage() {
        return "admin";
    }

//    @PostMapping("/signin")
//    public String signin(@RequestParam String email, @RequestParam String password) {
//
//        User user = userService.login(email, password);
//
//        if (user != null) {
//            return "home";
//        }
//
//        return "signin";
//    }
}
```

### src/test/java/bd/edu/seu/ssb/SpringSecurityBasicApplicationTests.java

```java
package bd.edu.seu.ssb;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SpringSecurityBasicApplicationTests {

    @Test
    void contextLoads() {
    }

}
```

### src/main/resources/templates/home.html

```html
<!DOCTYPE html>
<html lang="en"
      xmlns:th="http://www.thymeleaf.org"
      xmlns:sec="http://www.thymeleaf.org/extras/spring-security">

<head>
    <meta charset="UTF-8">
    <title>Home</title>
</head>

<body>

<h1>Welcome</h1>

<p>You have successfully logged in.</p>

<p>
    Logged in as:
    <strong sec:authentication="name"></strong>
</p>

<p>
    Role:
    <span sec:authentication="authorities"></span>
</p>

<br>

<div sec:authorize="hasRole('ADMIN')">
    <h3>Welcome, Administrator!</h3>
</div>

<div sec:authorize="hasRole('USER')">
    <h3>Welcome, User!</h3>
</div>

<div sec:authorize="hasAuthority('ROLE_USER')">
    <h3>Welcome, User!</h3>
</div>

<br>
<br>

<form th:action="@{/logout}" method="post" style="display:inline;">
    <button type="submit" class="logout-link">Sign Out</button>
</form>

</body>
</html>
```

### src/main/resources/templates/signin.html

```html
<!DOCTYPE html>
<html lang="en"
      xmlns:th="http://www.thymeleaf.org">

<head>
    <meta charset="UTF-8">
    <title>Sign In</title>
</head>

<body>

<h2>Sign In</h2>

<form th:action="@{/signin}" method="post">

    <input type="email"
           name="email"
           placeholder="Email">
    <br><br>

    <input type="password"
           name="password"
           placeholder="Password">
    <br><br>

    <button type="submit">
        Sign In
    </button>

</form>

<br>

<a th:href="@{/signup}">
    Create an account
</a>

</body>
</html>
```

### src/main/resources/templates/signup.html

```html
<!DOCTYPE html>
<html lang="en"
      xmlns:th="http://www.thymeleaf.org">

<head>
    <meta charset="UTF-8">
    <title>Sign Up</title>
</head>

<body>

<h2>Sign Up</h2>

<form th:action="@{/signup}" method="post">

    <input type="text"  name="name" placeholder="Name" required>
    <br><br>

    <input type="email" name="email" placeholder="Email" required>
    <br><br>

    <input type="password" name="password" placeholder="Password" required>
    <br><br>

    <label for="role">Role:</label>
    <select name="role" id="role" required>
        <option value="">Select Role</option>
        <option value="ROLE_USER">User</option>
        <option value="ROLE_ADMIN">Admin</option>
        <option value="CREATE_USER">Admin</option>
        <option value="UPDATE_USER">Admin</option>
    </select>
    <br><br>

    <button type="submit">
        Sign Up
    </button>

</form>

<br>

<a th:href="@{/signin}">
    Already have an account? Sign In
</a>

</body>
</html>
```

### src/main/resources/templates/user.html

```html
<!DOCTYPE html>
<html lang="en"
      xmlns:th="http://www.thymeleaf.org"
      xmlns:sec="http://www.thymeleaf.org/extras/spring-security">

<head>
    <meta charset="UTF-8">
    <title>User Page</title>
</head>

<body>

<h1>User Dashboard</h1>

<p>Welcome User!</p>

<p>
    Logged in as:
    <strong sec:authentication="name"></strong>
</p>

<p>
    Role:
    <span sec:authentication="authorities"></span>
</p>

<form th:action="@{/logout}" method="post" style="display:inline;">
    <button type="submit" class="logout-link">Sign Out</button>
</form>


</body>
</html>
```

### src/main/resources/templates/admin.html

```html
<!DOCTYPE html>
<html lang="en"
      xmlns:th="http://www.thymeleaf.org"
      xmlns:sec="http://www.thymeleaf.org/extras/spring-security">

<head>
    <meta charset="UTF-8">
    <title>Admin Page</title>
</head>

<body>

<h1>Admin Dashboard</h1>

<p>Welcome Administrator!</p>

<p>
    Logged in as:
    <strong sec:authentication="name"></strong>
</p>

<p>
    Role:
    <span sec:authentication="authorities"></span>
</p>

<form th:action="@{/logout}" method="post" style="display:inline;">
    <button type="submit" class="logout-link">Sign Out</button>
</form>


</body>
</html>
```

---

## 5. Adapting This for a New Project

A minimal checklist for porting the security model above into a new Spring Boot service:

1. **Add dependencies** — keep `spring-boot-starter-security` and `thymeleaf-extras-springsecurity6` (if using Thymeleaf). Add `spring-boot-starter-data-jpa` (or `jdbc`) and a database driver.
2. **Replace `UserService`** — implement `org.springframework.security.core.userdetails.UserDetailsService`. Have it return a Spring Security `UserDetails` built from a JPA entity that stores `email`, BCrypt `password`, and a `@ManyToMany Set<Role>`.
3. **Delete `CustomAuthenticationProvider`** — once you have a `UserDetailsService` + a `PasswordEncoder` bean, Spring Boot auto-configures a `DaoAuthenticationProvider`. No custom provider is needed.
4. **Keep `SecurityConfiguration`** — same `SecurityFilterChain` definition, same `BCryptPasswordEncoder` bean. Re-tune `requestMatchers(...)` for your new endpoints.
5. **CSRF** — leave it on (default) for browser form posts. Only disable it for stateless REST APIs using JWT/bearer tokens.
6. **Session policy** — for a JSON API, add `.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))` and add a JWT filter.
7. **Lock down `/signup`** — the current demo lets anyone create any role. In production, gate it behind authentication, validate input, and assign roles server-side (never trust a `<select>` value).
8. **Roles prefix** — keep storing roles as `ROLE_USER` / `ROLE_ADMIN` so `hasRole(...)` works, or override the default prefix with `GrantedAuthorityDefaults` if your naming differs.
9. **Password rules** — add validation (length, complexity) before `passwordEncoder.encode(...)`. Consider `DelegatingPasswordEncoder` for future algorithm migration.
10. **Test it** — add `spring-security-test` and write a `@WebMvcTest` or `@SpringBootTest` with `MockMvc` + `formLogin()` to cover at least one role-restricted path and one happy-path login.

---

## 6. Gotchas & Notes

- `CustomAuthenticationProvider` shadows the default `DaoAuthenticationProvider` for `UsernamePasswordAuthenticationToken`. If you keep both, only the first matching provider runs.
- `UserService.users` is a `private static` list. It is not request-scoped, not transactional, and not persisted — restart the app and every account is gone.
- `hasRole('X')` is sugar for `hasAuthority('ROLE_X')`. The `ROLE_` prefix is hard-coded by `RoleHierarchyImpl` defaults; rename it only via `GrantedAuthorityDefaults`.
- `server.servlet.session.timeout=1m` is intentionally aggressive for the demo; production should be longer or replaced by a stateless token strategy.
- `@PostMapping("/signin")` in `WebController` is commented out — the real login is handled by Spring Security's `UsernamePasswordAuthenticationFilter`, which is auto-wired to `POST /signin` by `.formLogin().loginPage("/signin")`. Your controller never sees the credentials.
- The `System.out.println` in `CustomAuthenticationProvider` is a debugging breadcrumb; remove it before shipping.
- `User` has no `equals`/`hashCode` override beyond what Lombok's `@Data` generates by field, which is fine for a demo but not what you want for entities in a `Set`/`Map` — use an ID field and override accordingly.