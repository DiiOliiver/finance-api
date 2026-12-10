package br.com.finance.commons.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.finance.commons.exception.BusinessException;
import br.com.finance.commons.exception.ResourceNotFoundException;
import br.com.finance.commons.exception.ServiceUnavailableException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

class ProblemDetailsHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new FakeController())
                .setControllerAdvice(new ProblemDetailsHandler())
                .build();
    }

    @Test
    void shouldReturnNotFoundForResourceNotFoundException() throws Exception {
        // dado / quando / então
        mockMvc.perform(get("/fake/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("Thing not found"))
                .andExpect(jsonPath("$.instance").value("/fake/not-found"));
    }

    @Test
    void shouldReturnUnprocessableContentForBusinessException() throws Exception {
        // dado / quando / então
        mockMvc.perform(get("/fake/business"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Rule violated"));
    }

    @Test
    void shouldReturnServiceUnavailableWithRetryAfter() throws Exception {
        // dado / quando / então
        mockMvc.perform(get("/fake/unavailable"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(header().string("Retry-After", "30"))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("conta-service is unavailable"));
    }

    @Test
    void shouldHideInternalMessageForUnexpectedException() throws Exception {
        // dado / quando / então
        mockMvc.perform(get("/fake/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred"));
    }

    @Test
    void shouldListInvalidFieldsForValidationError() throws Exception {
        // dado
        String body = """
                {"name": ""}
                """;

        // quando / então
        mockMvc.perform(post("/fake/validated").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Request has invalid fields"))
                .andExpect(jsonPath("$.errors[0].field").value("name"));
    }

    @Test
    void shouldReturnBadRequestForInvalidUuid() throws Exception {
        // dado / quando / então
        mockMvc.perform(get("/fake/items/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @RestController
    static class FakeController {

        @GetMapping("/fake/not-found")
        void notFound() {
            throw new ResourceNotFoundException("Thing not found");
        }

        @GetMapping("/fake/business")
        void business() {
            throw new BusinessException("Rule violated");
        }

        @GetMapping("/fake/unavailable")
        void unavailable() {
            throw new ServiceUnavailableException("conta-service is unavailable");
        }

        @GetMapping("/fake/unexpected")
        void unexpected() {
            throw new IllegalStateException("database password is secret");
        }

        @PostMapping("/fake/validated")
        void validated(@Valid @RequestBody FakeRequest request) {
        }

        @GetMapping("/fake/items/{id}")
        void item(@PathVariable UUID id) {
        }
    }

    record FakeRequest(@NotBlank String name) {
    }
}
