package com.example.hotelbookingsystem.security;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Slf4j
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("user", new User());
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute User user, BindingResult bindingResult) {
        log.info("Signup submitted: {}", user.getEmail());

        if (userService.findByEmail(user.getEmail()) != null) {
            bindingResult.rejectValue("email", "error.email", "Email is already registered");
        }

        if (bindingResult.hasErrors()) {
            return "signup";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.getRoles().add("ROLE_USER");
        userService.signup(user);

        return "redirect:/signin?registered=true";
    }

    @GetMapping("/signin")
    public String signinPage() {
        return "signin";
    }

    // NOTE: no @PostMapping("/signin") here on purpose.
    // Spring Security's UsernamePasswordAuthenticationFilter owns POST /signin
    // (configured via .formLogin().loginPage("/signin") in SecurityConfiguration).
}
