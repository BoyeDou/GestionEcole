package com.mamadou.scolaire.web.filter;

import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.service.RateLimiterService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RateLimitingFilterTest {

    private final RateLimitingFilter filtre = new RateLimitingFilter(new RateLimiterService(), 2, 30, 5);

    @Test
    void devraitRetourner429AuDelaDeLaLimite() throws Exception {
        for (int i = 0; i < 2; i++) {
            MockHttpServletResponse response = new MockHttpServletResponse();
            filtre.doFilter(requete(), response, new MockFilterChain());
            assertThat(response.getStatus()).isEqualTo(200);
        }

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chaine = new MockFilterChain();
        filtre.doFilter(requete(), response, chaine);

        assertThat(response.getStatus()).isEqualTo(429);
        assertThat(response.getHeader("Retry-After")).isNotBlank();
        assertThat(response.getContentAsString()).contains("Too Many Requests");
        assertThat(chaine.getRequest()).isNull();
    }

    @Test
    void devraitIgnorerLesAutresChemins() throws Exception {
        MockHttpServletRequest request = requete();
        request.setRequestURI("/api/messages/conversations");

        for (int i = 0; i < 5; i++) {
            MockHttpServletResponse response = new MockHttpServletResponse();
            filtre.doFilter(request, response, new MockFilterChain());
            assertThat(response.getStatus()).isEqualTo(200);
        }
    }

    private MockHttpServletRequest requete() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/public/verification/jeton");
        request.setRemoteAddr("10.0.0.1");
        return request;
    }
}
