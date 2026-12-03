package com.darijadiali.config;

import com.darijadiali.dto.LessonDtos.LessonForm;
import com.darijadiali.dto.LessonDtos.PhraseForm;
import com.darijadiali.dto.LessonDtos.QuestionForm;
import com.darijadiali.model.AppUser;
import com.darijadiali.model.Role;
import com.darijadiali.repository.AppUserRepository;
import com.darijadiali.repository.LessonRepository;
import com.darijadiali.service.AdminLessonService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

/** Au premier demarrage : cree le compte admin et charge les lecons de seed/lessons.json. */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository users;
    private final LessonRepository lessons;
    private final AdminLessonService adminLessonService;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Value("${app.admin.displayName}")
    private String adminDisplayName;

    @Value("classpath:seed/lessons.json")
    private Resource seedFile;

    record SeedLesson(String title, String description, String level, String category,
                              int duration, List<PhraseForm> phrases, List<QuestionForm> quiz) {
    }

    @Override
    public void run(String... args) throws Exception {
        createAdminIfMissing();
        if (lessons.count() == 0) {
            loadLessons();
        }
    }

    private void createAdminIfMissing() {
        if (users.existsByEmailIgnoreCase(adminEmail)) {
            return;
        }
        AppUser admin = new AppUser();
        admin.setEmail(adminEmail.toLowerCase());
        admin.setDisplayName(adminDisplayName);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRole(Role.ADMIN);
        users.save(admin);
        log.info("Compte administrateur cree : {}", adminEmail);
    }

    private void loadLessons() throws Exception {
        try (InputStream in = seedFile.getInputStream()) {
            List<SeedLesson> seeds = objectMapper.readValue(in, new TypeReference<>() {
            });
            for (SeedLesson seed : seeds) {
                adminLessonService.create(new LessonForm(null, seed.title(), seed.description(), seed.level(),
                        seed.category(), seed.duration(), true, seed.phrases(), seed.quiz()));
            }
            log.info("{} lecons chargees.", seeds.size());
        }
    }
}
