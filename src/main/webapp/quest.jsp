<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Побег из Подземелья</title>
    <link href="https://fonts.googleapis.com/css2?family=Cinzel:wght@400;700&family=MedievalSharp&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
    <style>
        :root {
            --dark-bg: #0c0c0c;
            --darker-bg: #1a1a2e;
            --gold: #ffd700;
            --bronze: #d4a76a;
            --wood: #8b4513;
            --stone: #654321;
            --success: #2d5016;
            --danger: #8b0000;
        }

        * { margin: 0; padding: 0; box-sizing: border-box; }

        body {
            font-family: 'MedievalSharp', cursive;
            background: linear-gradient(135deg, var(--dark-bg) 0%, var(--darker-bg) 100%);
            color: #e0e0e0;
            min-height: 100vh;
            padding: 20px;
            display: flex;
            justify-content: center;
            align-items: center;
            line-height: 1.6;
        }

        .game-container {
            max-width: 800px;
            width: 100%;
            background: rgba(40, 30, 20, 0.95);
            border: 2px solid var(--wood);
            border-radius: 15px;
            padding: 30px;
            box-shadow: 0 10px 30px rgba(0, 0, 0, 0.7);
            position: relative;
        }

        .game-container::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            height: 5px;
            background: linear-gradient(90deg, transparent, var(--gold), transparent);
            border-radius: 15px 15px 0 0;
        }

        .header {
            text-align: center;
            margin-bottom: 25px;
        }

        .header h1 {
            font-family: 'Cinzel', serif;
            color: var(--gold);
            font-size: 2.5rem;
            text-shadow: 0 2px 4px rgba(0, 0, 0, 0.8);
            margin-bottom: 5px;
        }

        .subtitle {
            color: var(--bronze);
            font-style: italic;
        }

        .error-message {
            background: rgba(139, 0, 0, 0.3);
            border: 1px solid var(--danger);
            border-radius: 8px;
            padding: 15px;
            margin-bottom: 20px;
            color: #ff6b6b;
            text-align: center;
            animation: fadeIn 0.5s ease;
        }

        .game-info {
            display: flex;
            justify-content: space-between;
            background: rgba(0, 0, 0, 0.3);
            padding: 10px 15px;
            border-radius: 8px;
            margin-bottom: 20px;
            font-size: 0.9rem;
            border: 1px solid var(--stone);
        }

        .info-item { color: var(--bronze); }
        .info-value { color: var(--gold); font-weight: bold; }

        .quest-text {
            background: rgba(20, 15, 10, 0.8);
            border: 1px solid var(--stone);
            border-radius: 10px;
            padding: 25px;
            margin-bottom: 25px;
            font-size: 1.1rem;
            min-height: 150px;
            white-space: pre-line;
            animation: fadeIn 0.8s ease;
        }

        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(10px); }
            to { opacity: 1; transform: translateY(0); }
        }

        .choices-container { margin-bottom: 25px; }

        .choice-item {
            margin-bottom: 10px;
            transition: transform 0.3s ease;
        }

        .choice-item:hover { transform: translateX(5px); }

        .choice-input { display: none; }

        .choice-label {
            display: block;
            background: rgba(50, 35, 20, 0.9);
            border: 1px solid var(--wood);
            border-radius: 8px;
            padding: 15px 15px 15px 45px;
            cursor: pointer;
            position: relative;
            transition: all 0.3s ease;
        }

        .choice-label:hover {
            background: rgba(70, 50, 30, 0.9);
            border-color: var(--bronze);
        }

        .choice-input:checked + .choice-label {
            background: rgba(80, 60, 30, 0.9);
            border-color: var(--gold);
            box-shadow: 0 0 10px rgba(255, 215, 0, 0.3);
        }

        .choice-label::before {
            content: '▶';
            position: absolute;
            left: 15px;
            color: var(--bronze);
        }

        .choice-input:checked + .choice-label::before {
            content: '✓';
            color: var(--gold);
        }

        .submit-btn {
            width: 100%;
            background: linear-gradient(to right, var(--wood), #a0522d);
            color: var(--gold);
            border: none;
            border-radius: 8px;
            padding: 15px;
            font-size: 1.2rem;
            font-weight: bold;
            cursor: pointer;
            transition: all 0.3s ease;
            margin-top: 10px;
        }

        .submit-btn:hover:not(:disabled) {
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(139, 69, 19, 0.4);
        }

        .submit-btn:disabled {
            opacity: 0.5;
            cursor: not-allowed;
        }

        .ending-screen {
            text-align: center;
            padding: 30px;
            background: rgba(0, 0, 0, 0.7);
            border-radius: 10px;
            border: 2px solid var(--gold);
            animation: pulse 2s infinite;
            margin-top: 20px;
        }

        @keyframes pulse {
            0%, 100% { box-shadow: 0 0 15px rgba(255, 215, 0, 0.3); }
            50% { box-shadow: 0 0 25px rgba(255, 215, 0, 0.6); }
        }

        .ending-title {
            color: var(--gold);
            font-size: 2rem;
            margin-bottom: 15px;
        }

        .inventory {
            background: rgba(30, 20, 10, 0.8);
            border-radius: 8px;
            padding: 15px;
            margin-top: 25px;
            border: 1px solid var(--stone);
        }

        .inventory-title {
            color: var(--bronze);
            margin-bottom: 10px;
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .inventory-items {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
        }

        .inventory-item {
            background: rgba(80, 60, 30, 0.7);
            border: 1px solid var(--bronze);
            border-radius: 6px;
            padding: 8px 12px;
            display: flex;
            align-items: center;
            gap: 8px;
        }

        .game-links {
            display: flex;
            justify-content: center;
            align-items: center;
            flex-wrap: wrap;
            gap: 15px;
            margin-top: 25px;
            padding-top: 20px;
            border-top: 1px solid var(--stone);
        }

        .game-link {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            color: var(--bronze);
            text-decoration: none;
            padding: 10px 15px;
            border: 1px solid var(--stone);
            border-radius: 8px;
            background: rgba(50, 35, 20, 0.9);
            transition: all 0.3s ease;
            font-size: 0.9rem;
            white-space: nowrap;
        }

        .game-link:hover {
            color: var(--gold);
            background: rgba(70, 50, 30, 0.9);
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(139, 69, 19, 0.3);
        }

        .game-link i {
            font-size: 1rem;
        }

        @media (max-width: 768px) {
            .game-container { padding: 20px; }
            .header h1 { font-size: 2rem; }
            .quest-text { padding: 20px; font-size: 1rem; }
            .choice-label { padding: 12px 12px 12px 40px; }
            .game-info { flex-direction: column; gap: 5px; }
            .game-links {
                flex-direction: column;
                gap: 10px;
            }
            .game-link {
                width: 100%;
                justify-content: center;
            }
        }
    </style>
</head>
<body>
<div class="game-container">
    <!-- Заголовок -->
    <div class="header">
        <h1><i class="fas fa-dungeon"></i> Побег из Подземелья</h1>
        <p class="subtitle">Выбери свою судьбу, путник...</p>
    </div>

    <!-- Сообщение об ошибке -->
    <c:if test="${not empty errorMessage}">
        <div class="error-message">
            <i class="fas fa-exclamation-triangle"></i> ${errorMessage}
        </div>
    </c:if>

    <!-- Информация об игре -->
    <div class="game-info">
        <div class="info-item">
            <i class="fas fa-map-marker-alt"></i> Локация:
            <span class="info-value">
                <c:choose>
                    <c:when test="${step.id == 'start'}">Старт</c:when>
                    <c:when test="${step.id.contains('end')}">
                        <c:choose>
                            <c:when test="${step.id.startsWith('good_')}">✓ Победа</c:when>
                            <c:otherwise>✗ Поражение</c:otherwise>
                        </c:choose>
                    </c:when>
                    <c:otherwise>${step.id}</c:otherwise>
                </c:choose>
            </span>
        </div>
        <div class="info-item">
            <i class="fas fa-user"></i> Игрок: <span class="info-value">${playerName}</span>
        </div>
    </div>

    <!-- Текст квеста -->
    <div class="quest-text">${step.text}</div>

    <!-- Концовка -->
    <c:if test="${step.ending}">
        <div class="ending-screen">
            <h2 class="ending-title">
                <c:choose>
                    <c:when test="${step.id.startsWith('good_')}">
                        <i class="fas fa-trophy"></i> Победа!
                    </c:when>
                    <c:otherwise>
                        <i class="fas fa-skull"></i> Конец пути
                    </c:otherwise>
                </c:choose>
            </h2>
            <p style="margin-bottom: 20px; font-size: 1.1rem;">${step.text}</p>

            <a href="quest?action=restart" class="submit-btn" style="text-decoration: none; display: inline-block; width: auto; padding: 12px 30px; margin-top: 20px;">
                <i class="fas fa-redo"></i> Новая игра
            </a>
        </div>
    </c:if>

    <!-- Форма выбора (если не концовка) -->
    <c:if test="${not step.ending}">
        <form action="quest" method="post" accept-charset="UTF-8">
            <div class="choices-container">
                <c:forEach var="option" items="${step.options}" varStatus="loop">
                    <div class="choice-item">
                        <input type="radio" name="choice" value="${option.key}" id="choice${loop.index}" class="choice-input" required>
                        <label for="choice${loop.index}" class="choice-label">
                                ${option.key}
                            <c:if test="${option.key.contains('ключ')}"><i class="fas fa-key" style="margin-left: 8px;"></i></c:if>
                            <c:if test="${option.key.contains('ламп')}"><i class="fas fa-lightbulb" style="margin-left: 8px;"></i></c:if>
                        </label>
                    </div>
                </c:forEach>

                <c:if test="${empty step.options}">
                    <p style="text-align: center; color: var(--bronze); padding: 20px;">
                        <i class="fas fa-exclamation-triangle"></i> Нет доступных вариантов
                    </p>
                </c:if>
            </div>

            <c:if test="${not empty step.options}">
                <button type="submit" class="submit-btn" id="submitBtn" disabled>
                    <i class="fas fa-forward"></i> Сделать выбор
                </button>
            </c:if>
        </form>
    </c:if>

    <!-- Инвентарь -->
    <c:if test="${not empty playerState and not empty playerState.inventory}">
        <div class="inventory">
            <h3 class="inventory-title"><i class="fas fa-backpack"></i> Инвентарь</h3>
            <div class="inventory-items">
                <c:set var="displayedItems" value=""/>
                <c:forEach var="item" items="${playerState.inventory}">
                    <c:if test="${not displayedItems.contains(item)}">
                        <c:set var="displayedItems" value="${displayedItems} ${item}"/>
                        <div class="inventory-item">
                            <c:choose>
                                <c:when test="${item == 'key'}">
                                    <i class="fas fa-key"></i> Ржавый ключ
                                </c:when>
                                <c:when test="${item == 'lamp'}">
                                    <i class="fas fa-lightbulb"></i> Масляная лампа
                                </c:when>
                                <c:when test="${item == 'knowledge'}">
                                    <i class="fas fa-map"></i> Знание карты
                                </c:when>
                                <c:otherwise>
                                    <i class="fas fa-gem"></i> ${item}
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </c:if>
                </c:forEach>
            </div>
        </div>
    </c:if>

    <!-- Ссылки  -->
    <div class="game-links">
        <a href="quest?action=restart" class="game-link confirm-restart">
            <i class="fas fa-redo"></i> Новая игра
        </a>
        <a href="quest" class="game-link confirm-refresh">
            <i class="fas fa-sync"></i> Обновить
        </a>
        <a href="${pageContext.request.contextPath}/welcome?action=changePlayer" class="game-link" id="changePlayerBtn">
            <i class="fas fa-user-circle"></i> Сменить игрока
        </a>
    </div>
</div>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        // Активация кнопки при выборе варианта
        const choices = document.querySelectorAll('.choice-input');
        const submitBtn = document.getElementById('submitBtn');

        if (choices.length && submitBtn) {
            choices.forEach(choice => {
                choice.addEventListener('change', () => {
                    submitBtn.disabled = false;
                    submitBtn.innerHTML = '<i class="fas fa-forward"></i> Сделать выбор';
                });
            });
        }

        // Плавное появление
        const questText = document.querySelector('.quest-text');
        if (questText) {
            questText.style.opacity = 0;
            setTimeout(() => {
                questText.style.transition = 'opacity 0.5s';
                questText.style.opacity = 1;
            }, 100);
        }

        // Обработка отправки формы
        const form = document.querySelector('form');
        if (form) {
            form.addEventListener('submit', function(e) {
                const selected = document.querySelector('.choice-input:checked');
                if (!selected) {
                    e.preventDefault();
                    alert('Выберите вариант!');
                    return;
                }

                if (submitBtn) {
                    submitBtn.disabled = true;
                    submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Отправка...';
                }
            });
        }

        // Обработка кнопки смены игрока
        const changePlayerBtn = document.getElementById('changePlayerBtn');
        if (changePlayerBtn) {
            changePlayerBtn.addEventListener('click', function(e) {
                if (!confirm('Сменить игрока? Текущий прогресс будет сброшен.')) {
                    e.preventDefault();
                    return false;
                }
                return true;
            });
        }
        // Подтверждение для "Новая игра"
        const restartButtons = document.querySelectorAll('.confirm-restart');
        restartButtons.forEach(button => {
            button.addEventListener('click', function(e) {
                if (!confirm('Начать новую игру? Весь текущий прогресс будет потерян.')) {
                    e.preventDefault();
                }
            });
        });
        // Подтверждение для "Обновить"
        const refreshButtons = document.querySelectorAll('.confirm-refresh');
        refreshButtons.forEach(button => {
            button.addEventListener('click', function(e) {
                if (!confirm('Обновить страницу? Текущие изменения могут быть потеряны.')) {
                    e.preventDefault();
                }
            });
        });
    });
</script>
</body>
</html>