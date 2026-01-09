package controller;

import model.PlayerState;
import model.QuestStep;
import service.QuestService;
import org.junit.jupiter.api.BeforeEach;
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
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class QuestServletTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher requestDispatcher;

    @Mock
    private QuestService questService;

    @InjectMocks
    private QuestServlet questServlet;

    private PlayerState playerState;
    private QuestStep questStep;

    @BeforeEach
    void setUp() {
        questServlet = new QuestServlet();

        playerState = new PlayerState();
        questStep = new QuestStep();
        questStep.setId("start");
        questStep.setText("Test text");
        questStep.setOptions(new HashMap<>());
        questStep.setEnding(false);

        // Инициализация сервлета
        try {
            questServlet.init();
        } catch (ServletException e) {
            fail("Servlet initialization failed: " + e.getMessage());
        }
    }

    @Test
    void testDoGetWithoutPlayerName() throws ServletException, IOException {
        when(request.getSession(true)).thenReturn(session);
        when(session.getAttribute("playerName")).thenReturn(null);
        when(request.getContextPath()).thenReturn("/context");

        questServlet.doGet(request, response);

        verify(response).sendRedirect("/context/welcome");
    }

    @Test
    void testDoGetWithPlayerName() throws ServletException, IOException {
        when(request.getSession(true)).thenReturn(session);
        when(session.getAttribute("playerName")).thenReturn("TestPlayer");
        when(session.getAttribute("playerState")).thenReturn(playerState);
        when(session.getAttribute("errorMessage")).thenReturn(null);
        when(request.getRequestDispatcher("/quest.jsp")).thenReturn(requestDispatcher);

        // Mock QuestService внутри сервлета
        QuestService mockService = mock(QuestService.class);
        when(mockService.getStep("start")).thenReturn(questStep);

        // Используем reflection для установки mock service
        try {
            var field = QuestServlet.class.getDeclaredField("questService");
            field.setAccessible(true);
            field.set(questServlet, mockService);
        } catch (Exception e) {
            fail("Failed to set questService field: " + e.getMessage());
        }

        questServlet.doGet(request, response);

        verify(request).setAttribute("step", questStep);
        verify(request).setAttribute("playerState", playerState);
        verify(request).setAttribute("playerName", "TestPlayer");
        verify(requestDispatcher).forward(request, response);
    }

    @Test
    void testDoGetWithRestartAction() throws ServletException, IOException {
        when(request.getSession(true)).thenReturn(session);
        when(session.getAttribute("playerName")).thenReturn("TestPlayer");
        when(request.getParameter("action")).thenReturn("restart");
        when(request.getRequestDispatcher("/quest.jsp")).thenReturn(requestDispatcher);

        questServlet.doGet(request, response);

        verify(session).removeAttribute("playerState");
        verify(session).removeAttribute("errorMessage");
    }

    @Test
    void testDoPostWithoutPlayerName() throws ServletException, IOException {
        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("playerName")).thenReturn(null);
        when(request.getContextPath()).thenReturn("/context");

        questServlet.doPost(request, response);

        verify(response).sendRedirect("/context/welcome");
    }

    @Test
    void testDoPostWithoutPlayerState() throws ServletException, IOException {
        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("playerName")).thenReturn("TestPlayer");
        when(session.getAttribute("playerState")).thenReturn(null);
        when(request.getContextPath()).thenReturn("/context");

        questServlet.doPost(request, response);

        verify(response).sendRedirect("/context/quest");
    }

    @Test
    void testDoPostWithEmptyChoice() throws ServletException, IOException {
        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("playerName")).thenReturn("TestPlayer");
        when(session.getAttribute("playerState")).thenReturn(playerState);
        when(request.getParameter("choice")).thenReturn("");
        when(request.getContextPath()).thenReturn("/context");

        questServlet.doPost(request, response);

        verify(session).setAttribute("errorMessage", "Вы не сделали выбор!");
        verify(response).sendRedirect("/context/quest");
    }

    @Test
    void testSetErrorMessageDarkTunnel() {
        QuestServlet servlet = new QuestServlet();

        // Используем reflection для тестирования приватного метода
        try {
            var method = QuestServlet.class.getDeclaredMethod("setErrorMessage",
                    HttpSession.class, String.class, String.class);
            method.setAccessible(true);

            HttpSession mockSession = mock(HttpSession.class);

            method.invoke(servlet, mockSession, "dark_tunnel", "Идти вперёд с лампой");
            verify(mockSession).setAttribute("errorMessage", "Нужна лампа, чтобы идти вперёд в темноте!");

        } catch (Exception e) {
            fail("Failed to test setErrorMessage: " + e.getMessage());
        }
    }
}