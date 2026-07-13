package com.oj.judge.dashboard.service;

import com.oj.judge.common.exception.ResourceNotFoundException;
import com.oj.judge.dashboard.dto.DashboardResponse;
import com.oj.judge.submission.dto.SubmissionSummaryResponse;
import com.oj.judge.submission.entity.Verdict;
import com.oj.judge.submission.repository.SubmissionRepository;
import com.oj.judge.user.dto.UserStatsResponse;
import com.oj.judge.user.entity.User;
import com.oj.judge.user.repository.UserRepository;
import com.oj.judge.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final int ACTIVITY_DAYS = 90;
    private static final int RECENT_LIMIT = 10;

    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        UserStatsResponse stats = userService.getStats(userId);

        Instant since = Instant.now().minus(ACTIVITY_DAYS, ChronoUnit.DAYS);
        List<DashboardResponse.DailyCountPoint> activity = submissionRepository
                .countDailySubmissions(userId, since).stream()
                .map(dc -> new DashboardResponse.DailyCountPoint(dc.getDay().toString(), dc.getCnt()))
                .toList();

        List<SubmissionSummaryResponse> recent = submissionRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(0, RECENT_LIMIT))
                .stream()
                .map(s -> new SubmissionSummaryResponse(
                        s.getId(), s.getProblemId(), null, null, user.getUsername(), null,
                        s.getVerdict().name(), s.getScore(), s.getTimeUsedMs(),
                        s.getMemoryUsedKb(), s.getCreatedAt()))
                .toList();

        long accepted = submissionRepository.countByUserIdAndVerdict(userId, Verdict.ACCEPTED);

        return new DashboardResponse(
                stats.problemsSolved(),
                stats.totalSubmissions(),
                accepted,
                stats.acceptanceRate(),
                user.getRating(),
                user.getMaxRating(),
                stats.solvedByDifficulty(),
                activity,
                recent);
    }
}
