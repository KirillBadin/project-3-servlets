package controller;

import model.QuestStep;
import model.PlayerState;
import service.QuestService;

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

    @Override
    public void init() throws ServletException {
        super.init();
        questService = new QuestService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(true);

        // Проверяем, ввел ли игрок имя
        String playerName = (String) session.getAttribute("playerName");
        if (playerName == null || playerName.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/welcome");
            return;
        }

        // Обработка сброса игры
        String action = request.getParameter("action");
        if ("restart".equals(action)) {
            session.removeAttribute("playerState");
            session.removeAttribute("errorMessage");
        }

        // Получаем или создаем состояние игрока
        PlayerState playerState = (PlayerState) session.getAttribute("playerState");
        if (playerState == null) {
            playerState = new PlayerState();
            session.setAttribute("playerState", playerState);
        }

        // Получаем текущий шаг
        String currentStepId = playerState.getCurrentStepId();
        QuestStep step = questService.getStep(currentStepId);

        // Если шаг не найден, начинаем сначала
        if (step == null) {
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
        }

        request.getRequestDispatcher("/quest.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();

        // Проверяем, есть ли имя игрока
        String playerName = (String) session.getAttribute("playerName");
        if (playerName == null || playerName.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/welcome");
            return;
        }

        PlayerState playerState = (PlayerState) session.getAttribute("playerState");
        if (playerState == null) {
            response.sendRedirect(request.getContextPath() + "/quest");
            return;
        }

        String choice = request.getParameter("choice");
        session.removeAttribute("errorMessage");

        if (choice != null && !choice.trim().isEmpty()) {
            String previousStepId = playerState.getCurrentStepId();
            QuestStep nextStep = questService.processChoice(playerState, choice);

            if (nextStep != null) {
                // Проверяем, не остались ли мы на том же шаге (зацикливание)
                if (nextStep.getId().equals(previousStepId)) {
                    setErrorMessage(session, previousStepId, choice);
                }
            } else {
                session.setAttribute("errorMessage", "Не удалось обработать ваш выбор. Попробуйте еще раз.");
            }
        } else {
            session.setAttribute("errorMessage", "Вы не сделали выбор!");
        }

        // Сохраняем обновленное состояние
        session.setAttribute("playerState", playerState);
        response.sendRedirect(request.getContextPath() + "/quest");
    }

    private void setErrorMessage(HttpSession session, String stepId, String choice) {
        String errorMessage = "Для этого действия нужен предмет из инвентаря!";

        if ("dark_tunnel".equals(stepId) && choice.contains("лампой")) {
            errorMessage = "Нужна лампа, чтобы идти вперёд в темноте!";
        } else if ("hall_escape".equals(stepId) && choice.contains("ключом")) {
            errorMessage = "Нужен ключ, чтобы открыть эту дверь!";
        }

        session.setAttribute("errorMessage", errorMessage);
    }
}