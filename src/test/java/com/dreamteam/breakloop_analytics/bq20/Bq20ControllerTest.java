package com.dreamteam.breakloop_analytics.bq20;

import com.dreamteam.breakloop_analytics.controller.Bq20Controller;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class Bq20ControllerTest {

    @Test
    void returnsTheThreeSources() throws Exception {
        ProfileLoadReader reader = mock(ProfileLoadReader.class);
        when(reader.readLoads()).thenReturn(List.of(
                new ProfileLoad("disk", 40),
                new ProfileLoad("network", 400)));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new Bq20Controller(new Bq20Service(reader))).build();

        mvc.perform(get("/api/analytics/bq20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sources[0].source").value("memory"))
                .andExpect(jsonPath("$.sources[0].loads").value(0))
                .andExpect(jsonPath("$.sources[1].medianMs").value(40.0))
                .andExpect(jsonPath("$.sources[1].timesFasterThanNetwork").value(10.0))
                .andExpect(jsonPath("$.sources[2].timesFasterThanNetwork").doesNotExist())
                .andExpect(jsonPath("$.lowSampleThreshold").value(5));
    }
}
