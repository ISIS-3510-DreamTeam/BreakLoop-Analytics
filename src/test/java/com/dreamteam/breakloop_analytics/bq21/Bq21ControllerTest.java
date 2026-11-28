package com.dreamteam.breakloop_analytics.bq21;

import com.dreamteam.breakloop_analytics.controller.Bq21Controller;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class Bq21ControllerTest {

    @Test
    void returnsEveryCatalogAchievementAndNeverUids() throws Exception {
        AchievementUnlockReader reader = mock(AchievementUnlockReader.class);
        List<AchievementUnlock> unlocks = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            unlocks.add(new AchievementUnlock("user" + i, "streak_7", 1L));
        }
        unlocks.add(new AchievementUnlock("user1", "focus_constant", 1L));
        when(reader.readUnlocks()).thenReturn(unlocks);

        MockMvc mvc = MockMvcBuilders.standaloneSetup(new Bq21Controller(new Bq21Service(reader))).build();

        mvc.perform(get("/api/analytics/bq21"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers").value(5))
                .andExpect(jsonPath("$.achievements.length()").value(5))
                .andExpect(jsonPath("$.achievements[0].achievementId").value("streak_7"))
                .andExpect(jsonPath("$.achievements[0].users").value(5))
                .andExpect(jsonPath("$.achievements[1].achievementId").value("focus_constant"))
                .andExpect(jsonPath("$.achievements[1].users").value(1))
                .andExpect(content().string(not(containsString("user1"))));
    }
}