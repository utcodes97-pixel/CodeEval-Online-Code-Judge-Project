package com.oj.judge.language.service;

import com.oj.judge.common.exception.BadRequestException;
import com.oj.judge.language.dto.LanguageResponse;
import com.oj.judge.language.entity.Language;
import com.oj.judge.language.repository.LanguageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LanguageService {

    private final LanguageRepository languageRepository;

    @Cacheable("languages")
    @Transactional(readOnly = true)
    public List<LanguageResponse> listEnabled() {
        return languageRepository.findByEnabledTrue().stream()
                .map(l -> new LanguageResponse(l.getId(), l.getName(), l.getCode(), l.getEnabled()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Language requireById(Long id) {
        return languageRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Unsupported language id: " + id));
    }
}
