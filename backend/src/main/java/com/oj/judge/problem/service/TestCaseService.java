package com.oj.judge.problem.service;

import com.oj.judge.common.exception.BadRequestException;
import com.oj.judge.common.exception.ResourceNotFoundException;
import com.oj.judge.problem.dto.TestCaseDto;
import com.oj.judge.problem.entity.TestCase;
import com.oj.judge.problem.mapper.ProblemMapper;
import com.oj.judge.problem.repository.ProblemRepository;
import com.oj.judge.problem.repository.TestCaseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages hidden test cases for a problem, including bulk upload from a
 * simple text format where each case is delimited by a line "---" and input
 * is separated from expected output by a line "===".
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TestCaseService {

    private static final String CASE_DELIMITER = "---";
    private static final String IO_DELIMITER = "===";

    private final TestCaseRepository testCaseRepository;
    private final ProblemRepository problemRepository;
    private final ProblemMapper problemMapper;

    @Transactional(readOnly = true)
    public List<TestCaseDto> list(Long problemId) {
        requireProblem(problemId);
        return testCaseRepository.findByProblemIdOrderByOrderingAsc(problemId).stream()
                .map(problemMapper::toTestCaseDto).toList();
    }

    @Transactional
    public TestCaseDto add(Long problemId, TestCaseDto dto) {
        requireProblem(problemId);
        int nextOrder = (int) testCaseRepository.countByProblemId(problemId);
        TestCase tc = TestCase.builder()
                .problemId(problemId)
                .ordering(dto.ordering() != null ? dto.ordering() : nextOrder)
                .input(dto.input())
                .expectedOutput(dto.expectedOutput())
                .points(dto.points() != null ? dto.points() : 0)
                .isSample(Boolean.TRUE.equals(dto.isSample()))
                .build();
        return problemMapper.toTestCaseDto(testCaseRepository.save(tc));
    }

    @Transactional
    public void delete(Long problemId, Long testCaseId) {
        TestCase tc = testCaseRepository.findById(testCaseId)
                .orElseThrow(() -> new ResourceNotFoundException("TestCase", testCaseId));
        if (!tc.getProblemId().equals(problemId)) {
            throw new BadRequestException("Test case does not belong to the specified problem");
        }
        testCaseRepository.delete(tc);
    }

    @Transactional
    public int bulkUpload(Long problemId, MultipartFile file, boolean replaceExisting) {
        requireProblem(problemId);
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file is empty");
        }
        List<TestCase> parsed = parse(problemId, file);
        if (parsed.isEmpty()) {
            throw new BadRequestException("No valid test cases found in the uploaded file");
        }
        if (replaceExisting) {
            testCaseRepository.deleteByProblemId(problemId);
        }
        int base = replaceExisting ? 0 : (int) testCaseRepository.countByProblemId(problemId);
        for (int i = 0; i < parsed.size(); i++) {
            parsed.get(i).setOrdering(base + i);
        }
        testCaseRepository.saveAll(parsed);
        log.info("Uploaded {} test cases for problem {}", parsed.size(), problemId);
        return parsed.size();
    }

    private List<TestCase> parse(Long problemId, MultipartFile file) {
        List<TestCase> result = new ArrayList<>();
        StringBuilder input = new StringBuilder();
        StringBuilder output = new StringBuilder();
        boolean readingOutput = false;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.equals(CASE_DELIMITER)) {
                    flush(problemId, input, output, result);
                    input.setLength(0);
                    output.setLength(0);
                    readingOutput = false;
                } else if (line.equals(IO_DELIMITER)) {
                    readingOutput = true;
                } else if (readingOutput) {
                    output.append(line).append('\n');
                } else {
                    input.append(line).append('\n');
                }
            }
            flush(problemId, input, output, result);
        } catch (IOException e) {
            throw new BadRequestException("Failed to read uploaded file: " + e.getMessage());
        }
        return result;
    }

    private void flush(Long problemId, StringBuilder input, StringBuilder output, List<TestCase> result) {
        if (input.length() == 0 && output.length() == 0) return;
        result.add(TestCase.builder()
                .problemId(problemId)
                .input(stripTrailingNewline(input.toString()))
                .expectedOutput(stripTrailingNewline(output.toString()))
                .points(0)
                .isSample(false)
                .build());
    }

    private String stripTrailingNewline(String s) {
        return s.endsWith("\n") ? s.substring(0, s.length() - 1) : s;
    }

    private void requireProblem(Long problemId) {
        if (!problemRepository.existsById(problemId)) {
            throw new ResourceNotFoundException("Problem", problemId);
        }
    }
}
