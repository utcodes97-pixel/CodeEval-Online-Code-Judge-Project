package com.oj.judge.user.mapper;

import com.oj.judge.user.dto.AdminUserResponse;
import com.oj.judge.user.dto.PublicUserResponse;
import com.oj.judge.user.dto.UserProfileResponse;
import com.oj.judge.user.entity.User;
import org.springframework.stereotype.Component;

/**
 * Maps {@link User} entities to the various response DTOs. Computed values
 * (rank, solved count) are supplied by the calling service.
 */
@Component
public class UserMapper {

    public UserProfileResponse toProfile(User u, long rank, long problemsSolved) {
        return new UserProfileResponse(
                u.getId(), u.getUsername(), u.getEmail(), u.getFullName(), u.getBio(),
                u.getCountry(), u.getAvatarUrl(), u.getRole().name(), u.getRating(),
                u.getMaxRating(), rank, problemsSolved, u.getCreatedAt());
    }

    public PublicUserResponse toPublic(User u, long rank, long problemsSolved) {
        return new PublicUserResponse(
                u.getId(), u.getUsername(), u.getFullName(), u.getBio(), u.getCountry(),
                u.getAvatarUrl(), u.getRating(), u.getMaxRating(), rank, problemsSolved, u.getCreatedAt());
    }

    public AdminUserResponse toAdmin(User u) {
        return new AdminUserResponse(
                u.getId(), u.getUsername(), u.getEmail(), u.getFullName(), u.getRole().name(),
                u.getRating(), u.getEnabled(), u.getEmailVerified(), u.getCreatedAt());
    }
}
