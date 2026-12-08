package com.oaknowledgelab.backend.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class LabWebTest {

    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new HealthController(), new LabErrorController())
            .addFilters(new TraceIdFilter())
            .build();

    @Test
    void reportsOnlyBootstrapHealthAndUsesServerTraceId() throws Exception {
        var result = mvc.perform(get("/api/lab/v1/health").header("X-Trace-Id", "client-supplied"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("UP"))
                .andExpect(jsonPath("$.data.scope").value("bootstrap"))
                .andExpect(jsonPath("$.error").doesNotHaveJsonPath())
                .andReturn();

        String traceId = result.getResponse().getHeader(TraceIdFilter.HEADER);
        assertThat(traceId).isNotNull();
        assertThat(UUID.fromString(traceId).toString()).isEqualTo(traceId);
        assertThat(traceId).isEqualTo(TraceIdFilter.forRequest(result.getRequest()));
        assertThat(result.getResponse().getContentAsString()).contains(traceId).doesNotContain("client-supplied");
        assertThat(MDC.get(TraceIdFilter.MDC_KEY)).isNull();
    }

    @Test
    void hasNoLegacyOrBusinessRouteAndDirectErrorPathDoesNotTrustStatusAttributes() throws Exception {
        mvc.perform(get("/api/v1/health")).andExpect(status().isNotFound()).andExpect(header().doesNotExist("Location"));
        mvc.perform(get("/api/lab/v1/documents")).andExpect(status().isNotFound());
        mvc.perform(get("/error").requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 500))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND_OR_NOT_VISIBLE"));
    }

    @ParameterizedTest
    @CsvSource({"400,400,VALIDATION_ERROR", "404,404,NOT_FOUND_OR_NOT_VISIBLE",
            "405,405,METHOD_NOT_ALLOWED", "406,406,NOT_ACCEPTABLE",
            "413,413,PAYLOAD_TOO_LARGE", "415,415,UNSUPPORTED_MEDIA_TYPE",
            "401,500,INTERNAL_ERROR", "403,500,INTERNAL_ERROR", "409,500,INTERNAL_ERROR",
            "422,500,INTERNAL_ERROR", "423,500,INTERNAL_ERROR", "429,500,INTERNAL_ERROR",
            "500,500,INTERNAL_ERROR", "502,500,INTERNAL_ERROR", "503,500,INTERNAL_ERROR",
            "418,500,INTERNAL_ERROR", "599,500,INTERNAL_ERROR", "200,500,INTERNAL_ERROR"})
    void mapsServletErrorDispatchToSafeEnvelope(int containerStatus, int expectedStatus, String code) throws Exception {
        var result = mvc.perform(get("/error")
                        .requestAttr(RequestDispatcher.ERROR_STATUS_CODE, containerStatus)
                        .requestAttr(RequestDispatcher.ERROR_MESSAGE, "synthetic-sensitive-message C:\\Users\\synthetic\\secret.txt")
                        .requestAttr(RequestDispatcher.ERROR_EXCEPTION, new RuntimeException("synthetic-sensitive-cause"))
                        .with(request -> {
                            TraceIdFilter.forRequest(request);
                            request.setDispatcherType(DispatcherType.ERROR);
                            return request;
                        }))
                .andExpect(status().is(expectedStatus))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value(code))
                .andExpect(jsonPath("$.error.message").isString())
                .andExpect(jsonPath("$.error.message").isNotEmpty())
                .andExpect(jsonPath("$.error.details").isEmpty())
                .andExpect(jsonPath("$.data").doesNotHaveJsonPath())
                .andReturn();
        String traceId = TraceIdFilter.forRequest(result.getRequest());
        assertThat(UUID.fromString(traceId).toString()).isEqualTo(traceId);
        assertThat(result.getResponse().getHeaders(TraceIdFilter.HEADER))
                .containsExactly(traceId);
        assertThat(result.getResponse().getContentAsString())
                .contains("\"traceId\":\"" + traceId + "\"")
                .doesNotContain("synthetic-sensitive-message", "synthetic-sensitive-cause",
                        "RuntimeException", "C:\\Users", "secret.txt");
    }

    @Test
    void malformedOrMissingContainerStatusUsesInternalErrorWithTheSameEnvelope() throws Exception {
        for (Object containerStatus : new Object[]{null, "400"}) {
            mvc.perform(get("/error").with(request -> {
                        request.setDispatcherType(DispatcherType.ERROR);
                        if (containerStatus != null) {
                            request.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, containerStatus);
                        }
                        return request;
                    }))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.error.code").value("INTERNAL_ERROR"))
                    .andExpect(jsonPath("$.traceId").isNotEmpty());
        }
    }

    @Test
    void preservesTraceAcrossDispatchAndRestoresMdcOnFailure() throws Exception {
        var request = new MockHttpServletRequest();
        var response = new MockHttpServletResponse();
        var filter = new TraceIdFilter();
        MDC.put(TraceIdFilter.MDC_KEY, "previous");
        try {
            assertThatThrownBy(() -> filter.doFilter(request, response, (req, res) -> {
                assertThat(MDC.get(TraceIdFilter.MDC_KEY)).isEqualTo(response.getHeader(TraceIdFilter.HEADER));
                throw new ServletException("synthetic failure");
            })).isInstanceOf(ServletException.class);
            assertThat(MDC.get(TraceIdFilter.MDC_KEY)).isEqualTo("previous");

            request.setDispatcherType(DispatcherType.ERROR);
            var redispatch = new MockHttpServletResponse();
            filter.doFilter(request, redispatch, (req, res) ->
                    assertThat(MDC.get(TraceIdFilter.MDC_KEY)).isEqualTo(response.getHeader(TraceIdFilter.HEADER)));
            assertThat(redispatch.getHeader(TraceIdFilter.HEADER)).isEqualTo(response.getHeader(TraceIdFilter.HEADER));
            assertThat(MDC.get(TraceIdFilter.MDC_KEY)).isEqualTo("previous");
        } finally {
            MDC.remove(TraceIdFilter.MDC_KEY);
        }
    }
}
