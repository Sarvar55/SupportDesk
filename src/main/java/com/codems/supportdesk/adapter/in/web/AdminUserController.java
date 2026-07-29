package com.codems.supportdesk.adapter.in.web;

import com.codems.supportdesk.application.port.in.UserManagementUseCase;
import com.codems.supportdesk.common.constants.ApplicationConstants;
import com.codems.supportdesk.domain.model.User;
import com.codems.supportdesk.domain.model.Role;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = ApplicationConstants.API_PREFIX + "/admin/users",
        version = ApplicationConstants.DEFAULT_API_VERSION)
public class AdminUserController {

    private final UserManagementUseCase users;

    public AdminUserController(UserManagementUseCase users) {
        this.users = users;
    }

    @PatchMapping("/{userId}/role")
    @Operation(summary = "Change a user's role")
    public ResponseEntity<BaseResponse<UserResponse>> changeRole(
            @PathVariable long userId, @Valid @RequestBody ChangeRoleRequest request) {
        UserResponse response = UserResponse.from(users.changeRole(userId, request.role()));
        return ResponseEntity.ok(BaseResponse.success(response, HttpStatus.OK.value()));
    }

    public record ChangeRoleRequest(@NotNull Role role) {}

    public record UserResponse(Long id, String email, String displayName, Role role, boolean enabled) {
        static UserResponse from(User user) {
            return new UserResponse(user.id(), user.email(), user.displayName(), user.role(), user.enabled());
        }
    }
}
