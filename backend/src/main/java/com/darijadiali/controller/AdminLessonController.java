package com.darijadiali.controller;

import com.darijadiali.dto.LessonDtos.LessonForm;
import com.darijadiali.dto.LessonDtos.LessonSummary;
import com.darijadiali.service.AdminLessonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/lessons")
@RequiredArgsConstructor
public class AdminLessonController {

    private final AdminLessonService adminLessonService;

    @GetMapping
    public List<LessonSummary> list() {
        return adminLessonService.list();
    }

    @GetMapping("/{id}")
    public LessonForm get(@PathVariable Long id) {
        return adminLessonService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LessonForm create(@Valid @RequestBody LessonForm form) {
        return adminLessonService.create(form);
    }

    @PutMapping("/{id}")
    public LessonForm update(@PathVariable Long id, @Valid @RequestBody LessonForm form) {
        return adminLessonService.update(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        adminLessonService.delete(id);
    }
}
