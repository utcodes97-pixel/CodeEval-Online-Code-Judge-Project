package com.oj.judge.admin.service;

import com.oj.judge.admin.dto.PlatformStatsResponse;
import com.oj.judge.common.dto.PagedResponse;
import com.oj.judge.common.exception.BadRequestException;
import com.oj.judge.common.exception.ResourceNotFoundException;
import com.oj.judge.contest.repository.ContestRepository;
import com.oj.judge.problem.repository.ProblemRepository;
import com.oj.judge.submission.entity.Verdict;
import com.oj.judge.submission.repository.SubmissionRepository;
import com.oj.judge.user.dto.AdminUserResponse;
import com.oj.judge.user.dto.UpdateUserRoleRequest;
import com.oj.judge.user.entity.Role;
import com.oj.judge.user.entity.User;
import com.oj.judge.user.mapper.UserMapper;
import com.oj.judge.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final ProblemRepository problemRepository;
    private final ContestRepository contestRepository;
    private final SubmissionRepository submissionRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public PagedResponse<AdminUserResponse> listUsers(String search, int page, int size) {
        PageRequest pr = PageRequest.of(page, Math.min(size, 100), Sort.by("id").ascending());
        Page<User> users = (search == null || search.isBlank())
                ? userRepository.findAll(pr)
                : userRepository.findByUsernameContainingIgnoreCase(search.trim(), pr);
        return PagedResponse.from(users, users.map(userMapper::toAdmin).getContent());
    }

    @Transactional
    public AdminUserResponse updateRole(Long userId, UpdateUserRoleRequest request) {
        User user = requireUser(userId);
        user.setRole(Role.valueOf(request.role()));
        userRepository.save(user);
        return userMapper.toAdmin(user);
    }

    @Transactional
    public AdminUserResponse setEnabled(Long userId, boolean enabled) {
        User user = requireUser(userId);
        user.setEnabled(enabled);
        userRepository.save(user);
        return userMapper.toAdmin(user);
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = requireUser(userId);
        if (user.getRole() == Role.ADMIN) {
            throw new BadRequestException("Admin accounts cannot be deleted via this endpoint");
        }
        userRepository.delete(user);
    }

    @Transactional(readOnly = true)
    public PlatformStatsResponse platformStats() {
        long totalUsers = userRepository.count();
        long totalProblems = problemRepository.count();
        long totalContests = contestRepository.count();
        long totalSubmissions = submissionRepository.count();

        long published = problemRepository.countByPublishedTrue();

        Map<String, Long> byVerdict = new LinkedHashMap<>();
        long accepted = 0;
        for (Verdict v : Verdict.values()) {
            long cnt = submissionRepository.countByVerdict(v);
            byVerdict.put(v.name(), cnt);
            if (v == Verdict.ACCEPTED) accepted = cnt;
        }
        double rate = totalSubmissions == 0 ? 0.0
                : Math.round((accepted * 10000.0) / totalSubmissions) / 100.0;

        return new PlatformStatsResponse(totalUsers, totalProblems, published, totalContests,
                totalSubmissions, accepted, rate, byVerdict);
    }

    private User requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }
}
