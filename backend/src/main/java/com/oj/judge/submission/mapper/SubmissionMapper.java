package com.oj.judge.submission.mapper;

import com.oj.judge.submission.dto.SubmissionResponse;
import com.oj.judge.submission.dto.SubmissionSummaryResponse;
import com.oj.judge.submission.entity.Submission;
import org.springframework.stereotype.Component;

@Component
public class SubmissionMapper {

    public SubmissionResponse toResponse(Submission s, String problemTitle, String problemSlug,
                                         String username, String language) {
        return new SubmissionResponse(
                s.getId(), s.getProblemId(), problemTitle, problemSlug, s.getContestId(),
                username, language, s.getVerdict().name(), s.getScore(), s.getTimeUsedMs(),
                s.getMemoryUsedKb(), s.getPassedTests(), s.getTotalTests(), s.getFailedTestIndex(),
                s.getCompileOutput(), s.getErrorMessage(), s.getCreatedAt(), s.getJudgedAt());
    }

    public SubmissionSummaryResponse toSummary(Submission s, String problemTitle, String problemSlug,
                                               String username, String language) {
        return new SubmissionSummaryResponse(
                s.getId(), s.getProblemId(), problemTitle, problemSlug, username, language,
                s.getVerdict().name(), s.getScore(), s.getTimeUsedMs(), s.getMemoryUsedKb(), s.getCreatedAt());
    }
}
