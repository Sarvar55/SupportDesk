package com.codems.supportdesk.adapter.in.web;

import com.codems.supportdesk.application.port.in.AuthUseCase;
import com.codems.supportdesk.common.constants.ApplicationConstants;
import com.codems.supportdesk.common.validation.UniqueEmail;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = ApplicationConstants.API_PREFIX + "/auth", version = ApplicationConstants.DEFAULT_API_VERSION)
@SecurityRequirements
public class AuthController {

    private final AuthUseCase auth;

    public AuthController(AuthUseCase auth) {
        this.auth = auth;
    }

    @PostMapping("/register")
    @Operation(summary = "Register an end-user and return a JWT")
    public ResponseEntity<BaseResponse<AuthUseCase.AuthResult>> register(@Valid @RequestBody RegisterRequest request) {
        AuthUseCase.AuthResult result = auth.register(
                new AuthUseCase.RegisterCommand(request.email(), request.password(), request.displayName()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(result, HttpStatus.CREATED.value()));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate and return a JWT")
    public ResponseEntity<BaseResponse<AuthUseCase.AuthResult>> login(
            @Valid @RequestBody LoginRequest request) {
        AuthUseCase.AuthResult result = auth.login(
                new AuthUseCase.LoginCommand(request.email(), request.password()));
        return ResponseEntity.ok(BaseResponse.success(result, HttpStatus.OK.value()));
    }

    public record RegisterRequest(
            @NotBlank @Email @UniqueEmail String email,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotBlank @Size(max = 120) String displayName
    ) {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
}
