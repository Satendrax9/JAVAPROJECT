package in.alomgooddeals.shop.controller;

import in.alomgooddeals.shop.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
/**
 * REST controller exposing public customer registration endpoints.
 */
public class AuthController {

    public record RegisterRequest(@NotBlank String fullName,
                                  @Email @NotBlank String email,
                                  String phone,
                                  @Size(min = 8) String password) { }

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterRequest r) {
        long id = userService.registerCustomer(r.fullName(), r.email(), r.phone(), r.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("userId", id));
    }
}
