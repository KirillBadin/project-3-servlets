package controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/welcome")
public class WelcomeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();

        // Проверяем, пришел ли запрос на смену игрока
        String action = request.getParameter("action");
        if ("changePlayer".equals(action)) {
            // Очищаем данные текущего игрока
            session.removeAttribute("playerName");
            session.removeAttribute("playerState");
            session.removeAttribute("errorMessage");
            System.out.println("DEBUG: Player data cleared for change player");
        }

        // Проверяем, есть ли уже имя в сессии
        String playerName = (String) session.getAttribute("playerName");

        if (playerName != null && !playerName.trim().isEmpty()) {
            // Если имя уже есть, перенаправляем в квест
            response.sendRedirect(request.getContextPath() + "/quest");
            return;
        }

        // Иначе показываем страницу приветствия
        request.getRequestDispatcher("/welcome.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String playerName = request.getParameter("playerName");

        if (playerName != null && !playerName.trim().isEmpty()) {
            // Сохраняем имя в сессии
            session.setAttribute("playerName", playerName.trim());
            System.out.println("DEBUG: Player name set: " + playerName);

            // Сбрасываем игру для нового игрока
            session.removeAttribute("playerState");
            session.removeAttribute("errorMessage");

            // Перенаправляем в квест
            response.sendRedirect(request.getContextPath() + "/quest");
        } else {
            // Если имя не введено, возвращаем с ошибкой
            request.setAttribute("error", "Пожалуйста, введите ваше имя!");
            request.getRequestDispatcher("/welcome.jsp").forward(request, response);
        }
    }
}