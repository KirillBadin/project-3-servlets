package controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/welcome")
public class WelcomeServlet extends HttpServlet {
    private static final Logger logger = LogManager.getLogger(WelcomeServlet.class);

    @Override
    public void init() throws ServletException {
        super.init();
        logger.info("WelcomeServlet initialized");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String sessionId = session.getId();
        logger.info("GET request to welcome page - Session: {}", sessionId);
        try {
        // Проверяем, пришел ли запрос на смену игрока
        String action = request.getParameter("action");
        if ("changePlayer".equals(action)) {
            String oldPlayer = (String) session.getAttribute("playerName");
            // Очищаем данные текущего игрока
            session.removeAttribute("playerName");
            session.removeAttribute("playerState");
            session.removeAttribute("errorMessage");
            logger.info("Player change requested. Old player: {}, Session: {}",
                    oldPlayer != null ? oldPlayer : "unknown", sessionId);
        }

        // Проверяем, есть ли уже имя в сессии
        String playerName = (String) session.getAttribute("playerName");

        if (playerName != null && !playerName.trim().isEmpty()) {
            logger.info("Player '{}' already registered, redirecting to quest", playerName);
            // Если имя уже есть, перенаправляем в квест
            response.sendRedirect(request.getContextPath() + "/quest");
            return;
        }

        logger.debug("Showing welcome page for session: {}", sessionId);
        // Иначе показываем страницу приветствия
        request.getRequestDispatcher("/welcome.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Error in WelcomeServlet.doGet", e);
            request.setAttribute("errorMessage", "Ошибка при загрузке страницы: " + e.getMessage());
            request.getRequestDispatcher("/error.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        try {
        String sessionId = session.getId();
        String playerName = request.getParameter("playerName");

        logger.info("POST request to welcome page - Session: {}, Player name submitted: {}",
                sessionId, playerName);

        if (playerName != null && !playerName.trim().isEmpty()) {
            // Сохраняем имя в сессии
            session.setAttribute("playerName", playerName.trim());
            logger.info("New player registered: '{}', Session: {}",
                    playerName.trim(), sessionId);

            // Сбрасываем игру для нового игрока
            session.removeAttribute("playerState");
            session.removeAttribute("errorMessage");

            // Перенаправляем в квест
            logger.debug("Redirecting player '{}' to quest", playerName.trim());
            response.sendRedirect(request.getContextPath() + "/quest");
        } else {
            // Если имя не введено, возвращаем с ошибкой
            request.setAttribute("error", "Пожалуйста, введите ваше имя!");
            logger.warn("Empty player name submitted for session: {}", sessionId);
            request.getRequestDispatcher("/welcome.jsp").forward(request, response);
        }
        } catch (Exception e) {
            logger.error("Error in WelcomeServlet.doPost", e);
            request.setAttribute("error", "Ошибка при регистрации: " + e.getMessage());
            request.getRequestDispatcher("/welcome.jsp").forward(request, response);
        }
    }
}