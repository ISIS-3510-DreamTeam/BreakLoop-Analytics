package com.dreamteam.breakloop_analytics.bq19;

import com.dreamteam.breakloop_analytics.controller.Bq19Controller;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class Bq19ControllerTest {

    @Test
    void returnsBothGroups() throws Exception {
        ProfileViewReader reader = mock(ProfileViewReader.class);
        long now = System.currentTimeMillis();
        when(reader.readUsersWithFriends()).thenReturn(List.of(
                new UserVisits(List.of(now, now, now), 7),
                new UserVisits(List.of(), 3)));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new Bq19Controller(new Bq19Service(reader))).build();

        mvc.perform(get("/api/analytics/bq19"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.frequentVisitors.users").value(1))
                .andExpect(jsonPath("$.frequentVisitors.averageStreak").value(7.0))
                .andExpect(jsonPath("$.frequentVisitors.lowSample").value(true))
                .andExpect(jsonPath("$.others.users").value(1))
                .andExpect(jsonPath("$.others.medianStreak").value(3.0))
                .andExpect(jsonPath("$.minVisits").value(3));
    }
}
