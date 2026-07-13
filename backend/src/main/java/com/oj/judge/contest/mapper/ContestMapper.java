package com.oj.judge.contest.mapper;

import com.oj.judge.contest.dto.ContestDetailResponse;
import com.oj.judge.contest.dto.ContestProblemResponse;
import com.oj.judge.contest.dto.ContestSummaryResponse;
import com.oj.judge.contest.entity.Contest;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class ContestMapper {

    public ContestSummaryResponse toSummary(Contest c, long participants, long problems) {
        return new ContestSummaryResponse(
                c.getId(), c.getSlug(), c.getTitle(), c.getDescription(),
                c.getStartTime(), c.getEndTime(), c.status(Instant.now()).name(),
                participants, problems, c.getPublished());
    }

    public ContestDetailResponse toDetail(Contest c, long participants, boolean registered,
                                          List<ContestProblemResponse> problems) {
        return new ContestDetailResponse(
                c.getId(), c.getSlug(), c.getTitle(), c.getDescription(),
                c.getStartTime(), c.getEndTime(), c.getPenaltyMinutes(),
                c.status(Instant.now()).name(), participants, c.getPublished(),
                registered, problems);
    }
}
