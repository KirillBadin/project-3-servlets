package controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WelcomeServletTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher requestDispatcher;

    @InjectMocks
    private WelcomeServlet welcomeServlet;

    @Test
    void testDoGetWithExistingPlayer() throws ServletException, IOException {
        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("playerName")).thenReturn("ExistingPlayer");
        when(request.getContextPath()).thenReturn("/context");

        welcomeServlet.doGet(request, response);

        verify(response).sendRedirect("/context/quest");
    }

    @Test
    void testDoGetWithoutPlayer() throws ServletException, IOException {
        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("playerName")).thenReturn(null);
        when(request.getRequestDispatcher("/welcome.jsp")).thenReturn(requestDispatcher);

        welcomeServlet.doGet(request, response);

        verify(requestDispatcher).forward(request, response);
    }

    @Test
    void testDoPostWithValidName() throws ServletException, IOException {
        when(request.getSession()).thenReturn(session);
        when(request.getParameter("playerName")).thenReturn("NewPlayer");
        when(request.getContextPath()).thenReturn("/context");

        welcomeServlet.doPost(request, response);

        verify(session).setAttribute("playerName", "NewPlayer");
        verify(session).removeAttribute("playerState");
        verify(session).removeAttribute("errorMessage");
        verify(response).sendRedirect("/context/quest");
    }

    @Test
    void testDoPostWithEmptyName() throws ServletException, IOException {
        when(request.getSession()).thenReturn(session);
        when(request.getParameter("playerName")).thenReturn("");
        when(request.getRequestDispatcher("/welcome.jsp")).thenReturn(requestDispatcher);

        welcomeServlet.doPost(request, response);

        verify(request).setAttribute("error", "Пожалуйста, введите ваше имя!");
        verify(requestDispatcher).forward(request, response);
    }

    @Test
    void testDoPostWithNullName() throws ServletException, IOException {
        when(request.getSession()).thenReturn(session);
        when(request.getParameter("playerName")).thenReturn(null);
        when(request.getRequestDispatcher("/welcome.jsp")).thenReturn(requestDispatcher);

        welcomeServlet.doPost(request, response);

        verify(request).setAttribute("error", "Пожалуйста, введите ваше имя!");
        verify(requestDispatcher).forward(request, response);
    }

    @Test
    void testDoGetWithChangePlayerAction() throws ServletException, IOException {
        when(request.getSession()).thenReturn(session);
        when(request.getParameter("action")).thenReturn("changePlayer");
        when(request.getRequestDispatcher("/welcome.jsp")).thenReturn(requestDispatcher);

        welcomeServlet.doGet(request, response);

        verify(session).removeAttribute("playerName");
        verify(session).removeAttribute("playerState");
        verify(session).removeAttribute("errorMessage");
        verify(requestDispatcher).forward(request, response);
    }
}