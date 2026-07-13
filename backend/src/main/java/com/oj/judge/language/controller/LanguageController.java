package com.oj.judge.language.controller;

import com.oj.judge.common.dto.ApiResponse;
import com.oj.judge.language.dto.LanguageResponse;
import com.oj.judge.language.service.LanguageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/languages")
@RequiredArgsConstructor
@Tag(name = "Languages", description = "Supported programming languages")
public class LanguageController {

    private final LanguageService languageService;

    @Operation(summary = "List enabled languages")
    @GetMapping
    public ResponseEntity<ApiResponse<List<LanguageResponse>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(languageService.listEnabled()));
    }
}
