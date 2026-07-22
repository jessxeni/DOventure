package com.example.app.score;

import com.example.app.mqtt.MqttGateway;
import com.example.app.user.User;
import com.example.app.user.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.contains;

@SpringBootTest
@AutoConfigureMockMvc
class ScoreWorkflowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private MqttGateway mqttGateway;

    @Test
    void createLoginVisitDuplicateAndVerifyScoreAndAchievementThroughHttp() throws Exception {
        String username = "workflow-" + UUID.randomUUID();
        User user = userRepository.save(new User(null, username, username + "@example.com", "Flow", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 0, new BCryptPasswordEncoder().encode("secret")));

        var loginResult = mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"secret\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(user.getId()))
                .andReturn();
        String jwt = (String) JsonPath.read(loginResult.getResponse().getContentAsString(), "$.token");

        mockMvc.perform(post("/api/visit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":" + user.getId() + ",\"mapObjectId\":9001,\"mapObjectType\":\"PARK\",\"points\":25}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/visit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":" + user.getId() + ",\"mapObjectId\":9001,\"mapObjectType\":\"PARK\",\"points\":25}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/score/" + user.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(25));

        mockMvc.perform(get("/api/score/me").header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").value(25))
                .andExpect(jsonPath("$.totalUsers").isNumber());

        mockMvc.perform(get("/api/score/achievements").header("Authorization", "Bearer " + jwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == 'first_steps')].progress").value(contains(1)))
                .andExpect(jsonPath("$[?(@.id == 'first_steps')].achieved").value(contains(true)));
    }
}


