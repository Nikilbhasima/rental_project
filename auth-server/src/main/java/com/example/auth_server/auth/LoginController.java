package com.example.auth_server.auth;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @author Anish Shrestha
 * @version 1.0.0
 * @since 10/13/26
 */
@Controller
public class LoginController {

    @GetMapping("/login")
    String login() {
        return "login";
    }
}
