package com.linkvault.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.linkvault.entity.User;

import jakarta.servlet.http.HttpServletRequest;

class JwtAuthenticationFilterTest {

    private static final String SECRET = "bG9jYWwtdmF1bHQtc2VjcmV0LWtleS1yZXBsYWNlLWZvci1wcm9kdWN0aW9u";

    private JwtService jwtService;
    private JwtAuthenticationFilter filter;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET);
        filter = new JwtAuthenticationFilter(jwtService);
    }

    @Test
    void rejectsProtectedApiWithoutBearerToken() throws Exception {
        MockHttpServletRequest request = request("/api/v1/urls");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(401, response.getStatus());
        assertNull(chain.getRequest());
    }

    @Test
    void rejectsInvalidBearerToken() throws Exception {
        MockHttpServletRequest request = request("/api/v1/urls");
        request.addHeader("Authorization", "Bearer invalid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertEquals(401, response.getStatus());
    }

    @Test
    void acceptsValidBearerTokenAndExposesAuthenticatedIdentity() throws Exception {
        User user = new User();
        user.setId(42L);
        user.setUsername("alice");
        MockHttpServletRequest request = request("/api/v1/urls");
        request.addHeader("Authorization", "Bearer " + jwtService.generateToken(user));
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(200, response.getStatus());
        assertNotNull(chain.getRequest());
        assertEquals(42L, request.getAttribute("authenticatedUserId"));
        assertEquals("alice", ((HttpServletRequest) chain.getRequest()).getUserPrincipal().getName());
    }

    @Test
    void leavesAuthRedirectAndSwaggerRoutesPublic() throws Exception {
        for (String path : new String[] {
                "/api/auth/login", "/shorturl/abc", "/swagger-ui/index.html", "/v3/api-docs"
        }) {
            MockHttpServletRequest request = request(path);
            MockHttpServletResponse response = new MockHttpServletResponse();
            MockFilterChain chain = new MockFilterChain();

            filter.doFilter(request, response, chain);

            assertEquals(200, response.getStatus(), path);
            assertNotNull(chain.getRequest(), path);
        }
    }

    private MockHttpServletRequest request(String path) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI(path);
        request.setServletPath(path);
        return request;
    }
}
