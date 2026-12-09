package com.eventPro.eventPro.security;


import com.eventPro.eventPro.model.Client;
import com.eventPro.eventPro.model.enums.RoleUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtAuthenticationFilterTest {

    private static final String SECRET = "ZGV2LXNlY3JldC1ldmVudHByby1taW5pbXVtLTI1Ni1iaXRzLTEyMzQ1Ng==";

    private final JwtService jwtService = new JwtService(new JwtProperties(SECRET, 900000, 604800000));
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService);
    private final UUID id = UUID.randomUUID();

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext(); // le contexte est global : on le nettoie apres chaque test
    }

    private MockHttpServletRequest OneRequest(String authorization) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (authorization != null) {
            request.addHeader("Authorization", authorization);
        }
        return request;
    }

    @Test
    void doFilter_tokenValide_connecteLUtilisateur() throws Exception {
        String token = jwtService.generateAccessToken(
                Client.builder().id(id).email("c@mail.com").role(RoleUser.CLIENT).build());
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(OneRequest("Bearer " + token), new MockHttpServletResponse(), chain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        AuthenticatedUser user = (AuthenticatedUser) auth.getPrincipal();
        assertEquals(id, user.id());
        assertEquals("c@mail.com", auth.getName());
        assertEquals("ROLE_CLIENT", auth.getAuthorities().iterator().next().getAuthority());
        assertNotNull(chain.getRequest()); // la requete a continue
    }

    @Test
    void doFilter_sansHeader_personneNEstConnecte() throws Exception {
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(OneRequest(null), new MockHttpServletResponse(), chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(chain.getRequest());
    }

    @Test
    void doFilter_tokenInvalide_personneNEstConnecte() throws Exception {
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(OneRequest("Bearer abc.def.ghi"), new MockHttpServletResponse(), chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(chain.getRequest());
    }

    @Test
    void doFilter_schemaBasic_estIgnore() throws Exception {
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(OneRequest("Basic dXNlcjpwYXNz"), new MockHttpServletResponse(), chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(chain.getRequest());
    }
}