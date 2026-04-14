package com.studyplanner.config;

import com.studyplanner.model.User;
import com.studyplanner.model.StudyPlan;
import com.studyplanner.model.Subject;
import com.studyplanner.model.Chapter;
import com.studyplanner.repository.UserRepository;
import com.studyplanner.repository.StudyPlanRepository;
import com.studyplanner.repository.SubjectRepository;
import com.studyplanner.repository.ChapterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DemoDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StudyPlanRepository studyPlanRepository;
    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            log.info("Initializing demo data...");

            // Create Demo User
            User user = new User();
            user.setName("Demo User");
            user.setEmail("demo@example.com");
            user.setPassword(passwordEncoder.encode("password123"));
            user = userRepository.save(user);

            // Create a Study Plan
            StudyPlan plan = new StudyPlan();
            plan.setUser(user);
            plan.setDailyStudyHours(4.0);
            plan.setExamDate(LocalDate.now().plusMonths(6));
            plan.setStatus("ACTIVE");
            plan = studyPlanRepository.save(plan);

            // Create a Subject
            Subject biology = new Subject();
            biology.setStudyPlan(plan);
            biology.setName("Biology");
            biology.setTotalChapters(2);
            biology.setDifficultyLevel(3);
            biology.setExamDate(LocalDate.now().plusMonths(1));
            biology = subjectRepository.save(biology);

            // Create Chapters
            Chapter c1 = new Chapter();
            c1.setSubject(biology);
            c1.setName("Cell Biology");
            c1.setChapterNumber(1);
            c1.setEstimatedHours(5.0);
            c1.setStatus("PENDING");
            chapterRepository.save(c1);

            Chapter c2 = new Chapter();
            c2.setSubject(biology);
            c2.setName("Genetics");
            c2.setChapterNumber(2);
            c2.setEstimatedHours(10.0);
            c2.setStatus("PENDING");
            chapterRepository.save(c2);

            log.info("Demo data initialized successfully!");
            log.info("Demo User: demo@example.com / password123");
            log.info("Study Plan ID: {}", plan.getId());
        } else {
            log.info("Database not empty, skipping demo data initialization.");
        }
    }
}
