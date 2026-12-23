package com.example.courseregistration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.UUID;

@SpringBootTest
@AutoConfigureMockMvc
class CourseOfferingApiTests {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void exposesStatusAndValidatesEnrollmentRequest() throws Exception {
        String offeringUrl = "/api/courses/" + CourseOfferingService.COURSE_ID;
        String stateBefore = mockMvc.perform(get(offeringUrl))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        mockMvc.perform(get("/api/courses/" + CourseOfferingService.COURSE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseId").value(CourseOfferingService.COURSE_ID))
                .andExpect(jsonPath("$.title").value("Demo course offering"))
                .andExpect(jsonPath("$.prerequisites").isEmpty())
                .andExpect(jsonPath("$.capacity").value(2));

        mockMvc.perform(post("/api/courses/" + CourseOfferingService.COURSE_ID + "/enroll")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get(offeringUrl))
                .andExpect(status().isOk())
                .andExpect(content().json(stateBefore));
    }

    @Test
    void enrollsWaitlistsDropsAndPromotesThroughTheApi() throws Exception {
        String courseId = CourseOfferingService.COURSE_ID;
        String learnerOne = "api-flow-" + UUID.randomUUID();
        String learnerTwo = "api-flow-" + UUID.randomUUID();
        String learnerThree = "api-flow-" + UUID.randomUUID();
        String enrollmentUrl = "/api/courses/" + courseId + "/enroll";
        String requestTemplate = "{\"learnerId\":\"%s\",\"completedPrerequisites\":[]}";

        mockMvc.perform(post(enrollmentUrl).contentType(MediaType.APPLICATION_JSON)
                        .content(requestTemplate.formatted(learnerOne)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENROLLED"));
        mockMvc.perform(post(enrollmentUrl).contentType(MediaType.APPLICATION_JSON)
                        .content(requestTemplate.formatted(learnerTwo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENROLLED"));
        mockMvc.perform(post(enrollmentUrl).contentType(MediaType.APPLICATION_JSON)
                        .content(requestTemplate.formatted(learnerThree)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WAITLISTED"));

        mockMvc.perform(delete("/api/courses/" + courseId + "/enrollments/" + learnerOne))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/courses/" + courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrolledLearners[0]").value(learnerTwo))
                .andExpect(jsonPath("$.enrolledLearners[1]").value(learnerThree))
                .andExpect(jsonPath("$.waitlistedLearners").isEmpty());
    }
}
