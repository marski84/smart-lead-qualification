package org.grow.smartleadqualification.messages;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
class MessageQueryControllerTest {

    private static final String REPORT_URI = "/api/v1/message/report";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getMessageStatusById_missingId_returnsNotFoundWithApiError() throws Exception {
        String uri = REPORT_URI + "/999999";

        mockMvc.perform(get(uri))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.path").value(uri))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.errorDescription").value("Message not found!"))
                .andExpect(jsonPath("$.errors", empty()));
    }

    @Test
    void getMessageStatusById_nonPositiveId_returnsValidationError() throws Exception {
        mockMvc.perform(get(REPORT_URI + "/-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errorDescription").value("Validation errors"))
                .andExpect(jsonPath("$.errors[0]").value("Message id must be greater than 0"));
    }

    @Test
    void getAll_unknownSortProperty_returnsBadRequestWithPropertyName() throws Exception {
        mockMvc.perform(get(REPORT_URI + "/all").param("sort", "nonexistent"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errorDescription").value("Not valid query params in request"))
                .andExpect(jsonPath("$.errors[0]").value("sort: unknown property: 'nonexistent'"));
    }
}
