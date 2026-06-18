package com.football.platform.api.interfaces;

import com.football.platform.auth.domain.AppUserFavorite;
import com.football.platform.auth.application.UserPrincipal;
import com.football.platform.auth.application.UserService;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.web.ApiResponse;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/favorites")
public class UserFavoriteApiController {

    private final UserService userService;

    public UserFavoriteApiController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ApiResponse<Void> add(@RequestBody FavoriteRequest request) {
        Long userId = requireUserId();
        userService.favorite(userId, request.matchId());
        return ApiResponse.ok();
    }

    @DeleteMapping
    public ApiResponse<Void> remove(@RequestBody FavoriteRequest request) {
        Long userId = requireUserId();
        userService.unfavorite(userId, request.matchId());
        return ApiResponse.ok();
    }

    @GetMapping
    public ApiResponse<List<FavoriteResponse>> list() {
        Long userId = requireUserId();
        return ApiResponse.ok(userService.listFavorites(userId).stream().map(this::toResponse).toList());
    }

    private FavoriteResponse toResponse(AppUserFavorite favorite) {
        return new FavoriteResponse(favorite.getId(), favorite.getMatchId(), favorite.getCreatedAt());
    }

    private Long requireUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal principal) {
            return principal.getId();
        }
        throw new BusinessException(1005, "用户未登录");
    }

    public record FavoriteRequest(@NotNull Long matchId) {
    }

    public record FavoriteResponse(Long id, Long matchId, java.time.LocalDateTime createdAt) {
    }
}