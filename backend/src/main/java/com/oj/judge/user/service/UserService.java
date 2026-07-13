package com.oj.judge.user.service;

import com.oj.judge.common.exception.BadRequestException;
import com.oj.judge.common.exception.ResourceNotFoundException;
import com.oj.judge.submission.entity.Verdict;
import com.oj.judge.submission.repository.SubmissionRepository;
import com.oj.judge.user.dto.*;
import com.oj.judge.user.entity.User;
import com.oj.judge.user.mapper.UserMapper;
import com.oj.judge.user.repository.UserRepository;
import com.oj.judge.user.repository.UserSolvedProblemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserSolvedProblemRepository solvedRepository;
    private final SubmissionRepository submissionRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public UserProfileResponse getOwnProfile(Long userId) {
        User user = requireUser(userId);
        return userMapper.toProfile(user, rankOf(user), solvedRepository.countByIdUserId(userId));
    }

    @Transactional(readOnly = true)
    public PublicUserResponse getPublicProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", username));
        return userMapper.toPublic(user, rankOf(user), solvedRepository.countByIdUserId(user.getId()));
    }

    @Transactional
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = requireUser(userId);
        if (request.fullName() != null) user.setFullName(request.fullName());
        if (request.bio() != null) user.setBio(request.bio());
        if (request.country() != null) user.setCountry(request.country());
        if (request.avatarUrl() != null) user.setAvatarUrl(request.avatarUrl());
        userRepository.save(user);
        return userMapper.toProfile(user, rankOf(user), solvedRepository.countByIdUserId(userId));
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = requireUser(userId);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public UserStatsResponse getStats(Long userId) {
        requireUser(userId);
        long total = submissionRepository.countByUserId(userId);
        long accepted = submissionRepository.countByUserIdAndVerdict(userId, Verdict.ACCEPTED);
        long solved = solvedRepository.countByIdUserId(userId);
        double acceptanceRate = total == 0 ? 0.0 : Math.round((accepted * 10000.0) / total) / 100.0;

        Map<String, Long> byDifficulty = new LinkedHashMap<>();
        byDifficulty.put("EASY", 0L);
        byDifficulty.put("MEDIUM", 0L);
        byDifficulty.put("HARD", 0L);
        submissionRepository.countSolvedByDifficulty(userId)
                .forEach(dc -> byDifficulty.put(dc.getDifficulty(), dc.getCnt()));

        Map<String, Long> byVerdict = new LinkedHashMap<>();
        submissionRepository.countByVerdictForUser(userId)
                .forEach(vc -> byVerdict.put(vc.getVerdict().name(), vc.getCnt()));

        return new UserStatsResponse(total, accepted, solved, acceptanceRate, byDifficulty, byVerdict);
    }

    private User requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private long rankOf(User user) {
        return userRepository.computeRatingRank(user.getRating());
    }
}
