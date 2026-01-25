package controller;

import model.QuestStep;
import model.PlayerState;
import service.QuestService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/quest")
public class QuestServlet extends HttpServlet {
    private QuestService questService;
    private static final Logger logger = LogManager.getLogger(QuestServlet.class);

    @Override
    public void init() throws ServletException {
        super.init();
        questService = new QuestService();
        logger.info("QuestServlet initialized");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(true);
        String sessionId = session.getId();
        String playerName = (String) session.getAttribute("playerName");

        logger.info("GET request - Session: {}, Player: {}", sessionId, playerName);
        try{
        // Проверяем, ввел ли игрок имя
        if (playerName == null || playerName.trim().isEmpty()) {
            logger.warn("No player name in session, redirecting to welcome");
            response.sendRedirect(request.getContextPath() + "/welcome");
            return;
        }

        // Обработка сброса игры
        String action = request.getParameter("action");
        if ("restart".equals(action)) {
            logger.info("Player '{}' restarted the game", playerName);
            session.removeAttribute("playerState");
            session.removeAttribute("errorMessage");
        }

        // Получаем или создаем состояние игрока
        PlayerState playerState = (PlayerState) session.getAttribute("playerState");
        if (playerState == null) {
            playerState = new PlayerState();
            session.setAttribute("playerState", playerState);
            logger.info("New game started for player '{}'", playerName);
        }

        // Получаем текущий шаг
        String currentStepId = playerState.getCurrentStepId();
        logger.debug("Player '{}' at step: {}", playerName, currentStepId);

        QuestStep step = questService.getStep(currentStepId);

        // Если шаг не найден, начинаем сначала
        if (step == null) {
            logger.warn("Step '{}' not found for player '{}', resetting to start",
                    currentStepId, playerName);
            playerState.setCurrentStepId("start");
            step = questService.getStep("start");
        }

        // Передаем данные в JSP
        request.setAttribute("step", step);
        request.setAttribute("playerState", playerState);
        request.setAttribute("playerName", playerName);

        // Передаем сообщение об ошибке, если есть
        String errorMessage = (String) session.getAttribute("errorMessage");
        if (errorMessage != null) {
            request.setAttribute("errorMessage", errorMessage);
            session.removeAttribute("errorMessage");
            logger.debug("Showing error message to player '{}': {}", playerName, errorMessage);
        }

        request.getRequestDispatcher("/quest.jsp").forward(request, response);
        logger.debug("Forwarded to quest.jsp for player '{}'", playerName);

        } catch (Exception e) {
            logger.error("Error in QuestServlet.doGet", e);
            request.setAttribute("errorMessage", "Ошибка при загрузке игры: " + e.getMessage());
            request.getRequestDispatcher("/error.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String sessionId = session.getId();
        String playerName = (String) session.getAttribute("playerName");

        logger.info("POST request - Session: {}, Player: {}", sessionId, playerName);
        try {
        // Проверяем, есть ли имя игрока
        if (playerName == null || playerName.trim().isEmpty()) {
            logger.warn("No player name in POST request, redirecting to welcome");
            response.sendRedirect(request.getContextPath() + "/welcome");
            return;
        }

        PlayerState playerState = (PlayerState) session.getAttribute("playerState");
        if (playerState == null) {
            logger.warn("No player state for player '{}', redirecting to quest", playerName);
            response.sendRedirect(request.getContextPath() + "/quest");
            return;
        }

        String choice = request.getParameter("choice");
        session.removeAttribute("errorMessage");

        logger.debug("Player '{}' choice: {}", playerName, choice);

        if (choice != null && !choice.trim().isEmpty()) {
            String previousStepId = playerState.getCurrentStepId();
            logger.info("Player '{}' making choice at step '{}': '{}'",
                    playerName, previousStepId, choice);

            QuestStep nextStep = questService.processChoice(playerState, choice);

            if (nextStep != null) {
                // Проверяем, не остались ли мы на том же шаге (зацикливание)
                if (nextStep.getId().equals(previousStepId)) {
                    setErrorMessage(session, previousStepId, choice);
                    logger.warn("Player '{}' stuck at step '{}' after choice '{}'",
                            playerName, previousStepId, choice);
                } else {
                    logger.info("Player '{}' moved from '{}' to '{}'",
                            playerName, previousStepId, nextStep.getId());
                }
            } else {
                session.setAttribute("errorMessage", "Не удалось обработать ваш выбор. Попробуйте еще раз.");
                logger.error("Failed to process choice for player '{}': {}", playerName, choice);
            }
        } else {
            session.setAttribute("errorMessage", "Вы не сделали выбор!");
            logger.warn("Player '{}' submitted empty choice", playerName);
        }

        // Сохраняем обновленное состояние
        session.setAttribute("playerState", playerState);
        response.sendRedirect(request.getContextPath() + "/quest");
        logger.debug("Redirected player '{}' to quest page", playerName);

        } catch (Exception e) {
            logger.error("Error in QuestServlet.doPost", e);
            session.setAttribute("errorMessage", "Ошибка при обработке выбора: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/quest");
        }
    }
    private void setErrorMessage(HttpSession session, String stepId, String choice) {
        String errorMessage = "Для этого действия нужен предмет из инвентаря!";

        if ("dark_tunnel".equals(stepId) && choice.contains("лампой")) {
            errorMessage = "Нужна лампа, чтобы идти вперёд в темноте!";
        } else if ("hall_escape".equals(stepId) && choice.contains("ключом")) {
            errorMessage = "Нужен ключ, чтобы открыть эту дверь!";
        }

        session.setAttribute("errorMessage", errorMessage);
        logger.debug("Set error message: {}", errorMessage);
    }
}