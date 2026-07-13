package com.oj.judge.dashboard.dto;

import com.oj.judge.submission.dto.SubmissionSummaryResponse;

import java.util.List;
import java.util.Map;

public record DashboardResponse(
        long problemsSolved,
        long totalSubmissions,
        long acceptedSubmissions,
        double accuracy,
        int currentRating,
        int maxRating,
        Map<String, Long> solvedByDifficulty,
        List<DailyCountPoint> submissionActivity,
        List<SubmissionSummaryResponse> recentActivity) {

    public record DailyCountPoint(String date, long count) {}
}
