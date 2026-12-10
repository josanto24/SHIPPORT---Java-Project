package com.shipportmanagement.controller;

import com.shipportmanagement.model.UserRole;
import com.shipportmanagement.service.AuthenticationService;
import com.shipportmanagement.service.AuthenticationSessionService;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ServletFlowTest {

    @Test
    void registrationServletRoutesAreNoLongerAvailable() throws Exception {
        AuthenticationService auth = mock(AuthenticationService.class);
        AuthenticationSessionService sessions = mock(AuthenticationSessionService.class);
        ExposedAuthenticationServlet servlet = new ExposedAuthenticationServlet(auth, sessions);
        MockHttpServletRequest getRequest = request("/servlet/auth/register", "/register");
        MockHttpServletResponse getResponse = new MockHttpServletResponse();
        servlet.get(getRequest, getResponse);
        assertEquals(404, getResponse.getStatus());

        MockHttpServletRequest postRequest = request("/servlet/auth/register", "/register");
        postRequest.setMethod("POST");
        MockHttpServletResponse postResponse = new MockHttpServletResponse();
        servlet.post(postRequest, postResponse);
        assertEquals(404, postResponse.getStatus());
    }

    @Test
    void logoutServletInvalidatesTheCurrentSessionAndRedirects() throws Exception {
        AuthenticationService auth = mock(AuthenticationService.class);
        AuthenticationSessionService sessions = mock(AuthenticationSessionService.class);
        ExposedAuthenticationServlet servlet = new ExposedAuthenticationServlet(auth, sessions);
        MockHttpServletRequest request = request("/servlet/auth/logout", "/logout");
        HttpSession session = mock(HttpSession.class);
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();

        servlet.get(request, response);

        verify(sessions).invalidateSession(session);
        verify(sessions).clearSessionCookie(request, response);
        assertEquals("/shipport/login.html", response.getRedirectedUrl());
    }

    @Test
    void dashboardRedirectsUnauthenticatedRequestToLogin() throws Exception {
        AuthenticationSessionService sessions = mock(AuthenticationSessionService.class);
        ExposedDashboardServlet servlet = new ExposedDashboardServlet(sessions);
        MockHttpServletRequest request = request("/shipport/servlet/auth/dashboard", null);
        MockHttpServletResponse response = new MockHttpServletResponse();

        servlet.get(request, response);

        assertEquals("/shipport/login.html", response.getRedirectedUrl());
    }

    @Test
    void authenticatedDashboardForwardsToProtectedJspWithIdentity() throws Exception {
        AuthenticationSessionService sessions = mock(AuthenticationSessionService.class);
        ExposedDashboardServlet servlet = new ExposedDashboardServlet(sessions);
        ForwardTrackingRequest request = new ForwardTrackingRequest();
        request.setRequestURI("/shipport/servlet/auth/dashboard");
        request.setContextPath("/shipport");
        HttpSession session = mock(HttpSession.class);
        request.setSession(session);
        when(sessions.hasValidRole(session)).thenReturn(true);
        when(sessions.getSessionUser(session)).thenReturn(Map.of(
                "fullName", "Test <User>", "username", "test-user", "role", UserRole.ADMIN.name()));
        MockHttpServletResponse response = new MockHttpServletResponse();

        servlet.get(request, response);

        assertEquals("Test &lt;User&gt;", request.getAttribute("dashboardDisplayName"));
        assertEquals("Administrator", request.getAttribute("dashboardRoleLabel"));
        assertEquals("/WEB-INF/jsp/dashboard.jsp", request.dispatchPath);
    }

    private MockHttpServletRequest request(String uri, String pathInfo) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI(uri);
        request.setContextPath("/shipport");
        request.setPathInfo(pathInfo);
        return request;
    }

    private static final class ExposedAuthenticationServlet extends AuthenticationServlet {
        private ExposedAuthenticationServlet(AuthenticationService auth, AuthenticationSessionService sessions) {
            super(auth, sessions);
        }

        private void post(MockHttpServletRequest request, MockHttpServletResponse response) throws Exception {
            doPost(request, response);
        }

        private void get(MockHttpServletRequest request, MockHttpServletResponse response) throws Exception {
            doGet(request, response);
        }
    }

    private static final class ExposedDashboardServlet extends DashboardServlet {
        private ExposedDashboardServlet(AuthenticationSessionService sessions) {
            super(sessions);
        }

        private void get(MockHttpServletRequest request, MockHttpServletResponse response) throws Exception {
            doGet(request, response);
        }
    }

    private static final class ForwardTrackingRequest extends MockHttpServletRequest {
        private String dispatchPath;

        @Override
        public RequestDispatcher getRequestDispatcher(String path) {
            this.dispatchPath = path;
            return mock(RequestDispatcher.class);
        }
    }
}
