package com.oj.judge.problem.mapper;

import com.oj.judge.problem.dto.*;
import com.oj.judge.problem.entity.Problem;
import com.oj.judge.problem.entity.ProblemSample;
import com.oj.judge.problem.entity.Tag;
import com.oj.judge.problem.entity.TestCase;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class ProblemMapper {

    public ProblemSummaryResponse toSummary(Problem p) {
        return new ProblemSummaryResponse(
                p.getId(), p.getSlug(), p.getTitle(), p.getDifficulty().name(),
                tagNames(p), p.getTotalSubmissions(), p.getAcceptedSubmissions(),
                acceptanceRate(p), p.getPublished());
    }

    public ProblemDetailResponse toDetail(Problem p) {
        List<SampleDto> samples = p.getSamples().stream()
                .sorted(Comparator.comparingInt(ProblemSample::getOrdering))
                .map(s -> new SampleDto(s.getOrdering(), s.getInput(), s.getOutput(), s.getExplanation()))
                .toList();
        return new ProblemDetailResponse(
                p.getId(), p.getSlug(), p.getTitle(), p.getStatement(), p.getInputFormat(),
                p.getOutputFormat(), p.getConstraints(), p.getExplanation(), p.getDifficulty().name(),
                p.getTimeLimitMs(), p.getMemoryLimitMb(), tagNames(p), samples,
                p.getTotalSubmissions(), p.getAcceptedSubmissions(), acceptanceRate(p), p.getPublished());
    }

    public TestCaseDto toTestCaseDto(TestCase tc) {
        return new TestCaseDto(tc.getId(), tc.getOrdering(), tc.getInput(),
                tc.getExpectedOutput(), tc.getPoints(), tc.getIsSample());
    }

    public TagResponse toTagResponse(Tag tag) {
        return new TagResponse(tag.getId(), tag.getName(), tag.getSlug());
    }

    private List<String> tagNames(Problem p) {
        return p.getTags().stream().map(Tag::getName).sorted().toList();
    }

    private double acceptanceRate(Problem p) {
        if (p.getTotalSubmissions() == 0) return 0.0;
        return Math.round((p.getAcceptedSubmissions() * 10000.0) / p.getTotalSubmissions()) / 100.0;
    }
}
