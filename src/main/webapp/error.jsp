<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Ошибка</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f5f5f5;
            margin: 0;
            padding: 20px;
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
        }

        .error-container {
            background: white;
            border-radius: 8px;
            padding: 30px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            max-width: 500px;
            text-align: center;
        }

        .error-title {
            color: #e74c3c;
            font-size: 24px;
            margin-bottom: 20px;
        }

        .error-message {
            color: #333;
            margin-bottom: 25px;
            line-height: 1.5;
        }

        .back-button {
            background-color: #3498db;
            color: white;
            border: none;
            padding: 10px 20px;
            border-radius: 4px;
            cursor: pointer;
            font-size: 16px;
            text-decoration: none;
            display: inline-block;
        }

        .back-button:hover {
            background-color: #2980b9;
        }
    </style>
</head>
<body>
<div class="error-container">
    <h1 class="error-title">
        <c:choose>
            <c:when test="${pageContext.errorData.statusCode == 404}">
                <i class="fas fa-map-signs"></i> Страница не найдена
            </c:when>
            <c:when test="${pageContext.errorData.statusCode == 500}">
                <i class="fas fa-exclamation-triangle"></i> Ошибка сервера
            </c:when>
            <c:otherwise>
                <i class="fas fa-times-circle"></i> Произошла ошибка
            </c:otherwise>
        </c:choose>
    </h1>

    <div class="error-message">
        <c:choose>
            <c:when test="${not empty errorMessage}">
                ${errorMessage}
            </c:when>
            <c:when test="${pageContext.errorData.statusCode == 404}">
                Запрашиваемая страница не существует или была перемещена.
            </c:when>
            <c:when test="${pageContext.errorData.statusCode == 500}">
                На сервере произошла внутренняя ошибка. Пожалуйста, попробуйте позже.
            </c:when>
            <c:otherwise>
                Произошла непредвиденная ошибка.
            </c:otherwise>
        </c:choose>
    </div>

    <div>
        <button onclick="window.history.back()" class="back-button">
            <i class="fas fa-arrow-left"></i> Вернуться назад
        </button>

        <a href="${pageContext.request.contextPath}/quest" class="back-button" style="margin-left: 10px;">
            <i class="fas fa-home"></i> В игру
        </a>
    </div>

    <c:if test="${pageContext.errorData.statusCode != 0}">
        <div style="margin-top: 20px; color: #7f8c8d; font-size: 12px;">
            Код ошибки: ${pageContext.errorData.statusCode}
        </div>
    </c:if>
</div>

<script src="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/js/all.min.js"></script>
</body>
</html>