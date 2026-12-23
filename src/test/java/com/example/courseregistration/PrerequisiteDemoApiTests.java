package com.example.courseregistration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("prerequisite-demo")
class PrerequisiteDemoApiTests {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void requiresConfiguredPrerequisiteForEnrollment() throws Exception {
        String courseId = CourseOfferingService.COURSE_ID;
        String enrollmentUrl = "/api/courses/" + courseId + "/enroll";
        String learnerWithoutPrerequisite = "profile-demo-missing-" + UUID.randomUUID();
        String eligibleLearner = "profile-demo-ready-" + UUID.randomUUID();

        mockMvc.perform(get("/api/courses/" + courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prerequisites[0]").value("PREREQUISITE-1"));

        mockMvc.perform(post(enrollmentUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"learnerId\":\"" + learnerWithoutPrerequisite
                                + "\",\"completedPrerequisites\":[]}"))
                .andExpect(status().isUnprocessableEntity());

        mockMvc.perform(post(enrollmentUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"learnerId\":\"" + eligibleLearner
                                + "\",\"completedPrerequisites\":[\"PREREQUISITE-1\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENROLLED"));
    }
}
