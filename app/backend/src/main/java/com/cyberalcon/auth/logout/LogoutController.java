package com.cyberalcon.auth.logout;

import com.cyberalcon.common.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@Slf4j
public class LogoutController {

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(HttpServletRequest request) {

        String token = request.getHeader("Authorization");
        log.info("Logout request received. Token={}", token != null ? "PRESENT" : "NOT_PRESENT");

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Logout successful", null)
        );
    }
}