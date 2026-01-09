<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Побег из Подземелья - Начало</title>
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
            position: relative;
            overflow-x: hidden;
        }

        /* Эффект свечения факелов */
        body::before {
            content: '';
            position: fixed;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            background:
                    radial-gradient(circle at 10% 20%, rgba(255, 140, 0, 0.15) 0%, transparent 25%),
                    radial-gradient(circle at 90% 30%, rgba(255, 69, 0, 0.1) 0%, transparent 25%),
                    radial-gradient(circle at 50% 80%, rgba(255, 215, 0, 0.08) 0%, transparent 30%);
            pointer-events: none;
            z-index: -1;
            animation: torch-flicker 4s infinite alternate;
        }

        @keyframes torch-flicker {
            0%, 100% { opacity: 0.8; }
            50% { opacity: 1; }
        }

        .welcome-container {
            max-width: 900px;
            width: 100%;
            background: rgba(40, 30, 20, 0.95);
            border: 3px solid var(--wood);
            border-radius: 15px;
            padding: 40px;
            box-shadow:
                    0 15px 35px rgba(0, 0, 0, 0.8),
                    inset 0 1px 0 rgba(255, 255, 255, 0.1),
                    0 0 30px rgba(139, 69, 19, 0.4);
            position: relative;
            overflow: hidden;
            animation: fadeInUp 1s ease-out;
        }

        @keyframes fadeInUp {
            from {
                opacity: 0;
                transform: translateY(30px) scale(0.95);
            }
            to {
                opacity: 1;
                transform: translateY(0) scale(1);
            }
        }

        /* Декоративные элементы */
        .welcome-container::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            height: 5px;
            background: linear-gradient(90deg,
            transparent 0%,
            var(--bronze) 20%,
            var(--gold) 50%,
            var(--bronze) 80%,
            transparent 100%);
        }

        .welcome-container::after {
            content: '⚔️';
            position: absolute;
            top: -25px;
            left: 50%;
            transform: translateX(-50%);
            background: var(--darker-bg);
            color: var(--gold);
            width: 50px;
            height: 50px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 24px;
            border: 3px solid var(--wood);
            box-shadow: 0 0 20px rgba(255, 215, 0, 0.3);
        }

        .header {
            text-align: center;
            margin-bottom: 30px;
            position: relative;
        }

        .header h1 {
            font-family: 'Cinzel', serif;
            color: var(--gold);
            font-size: 3rem;
            text-shadow:
                    0 0 15px rgba(255, 215, 0, 0.5),
                    0 3px 6px rgba(0, 0, 0, 0.9),
                    3px 3px 0 var(--wood);
            margin-bottom: 10px;
            letter-spacing: 3px;
        }

        .subtitle {
            color: var(--bronze);
            font-style: italic;
            font-size: 1.2rem;
        }

        /* Блок с предысторией */
        .story-section {
            background: rgba(20, 15, 10, 0.7);
            border: 2px solid var(--stone);
            border-radius: 10px;
            padding: 30px;
            margin-bottom: 30px;
            box-shadow:
                    inset 0 0 20px rgba(0, 0, 0, 0.5),
                    0 5px 15px rgba(0, 0, 0, 0.3);
            position: relative;
        }

        .story-section::before {
            content: '📜';
            position: absolute;
            top: -20px;
            left: 50%;
            transform: translateX(-50%);
            background: var(--darker-bg);
            color: var(--bronze);
            width: 40px;
            height: 40px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 20px;
            border: 2px solid var(--stone);
        }

        .story-title {
            color: var(--gold);
            font-size: 1.5rem;
            margin-bottom: 15px;
            text-align: center;
            font-family: 'Cinzel', serif;
        }

        .story-text {
            font-size: 1.1rem;
            line-height: 1.7;
            text-align: justify;
        }

        .story-text p {
            margin-bottom: 15px;
        }

        .story-text ul {
            margin: 15px 0 15px 30px;
        }

        .story-text li {
            margin-bottom: 8px;
            position: relative;
        }

        .story-text li::before {
            content: '•';
            color: var(--bronze);
            position: absolute;
            left: -15px;
        }

        /* Форма ввода имени */
        .name-form-section {
            background: rgba(30, 20, 10, 0.8);
            border: 2px solid var(--wood);
            border-radius: 10px;
            padding: 30px;
            margin-bottom: 30px;
            text-align: center;
        }

        .name-form-title {
            color: var(--gold);
            font-size: 1.4rem;
            margin-bottom: 20px;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 10px;
        }

        .name-input-container {
            position: relative;
            max-width: 400px;
            margin: 0 auto 25px;
        }

        .name-input {
            width: 100%;
            padding: 18px 20px 18px 50px;
            background: rgba(50, 35, 20, 0.9);
            border: 2px solid var(--stone);
            border-radius: 8px;
            color: var(--gold);
            font-size: 1.2rem;
            font-family: 'MedievalSharp', cursive;
            transition: all 0.3s ease;
            outline: none;
        }

        .name-input:focus {
            border-color: var(--gold);
            box-shadow: 0 0 15px rgba(255, 215, 0, 0.3);
            background: rgba(60, 45, 30, 0.9);
        }

        .name-input::placeholder {
            color: rgba(212, 167, 106, 0.6);
        }

        .name-input-container::before {
            content: '👤';
            position: absolute;
            left: 15px;
            top: 50%;
            transform: translateY(-50%);
            font-size: 1.3rem;
            color: var(--bronze);
        }

        /* Кнопка начала */
        .start-button {
            background: linear-gradient(135deg,
            var(--wood) 0%,
            #a0522d 50%,
            var(--wood) 100%);
            color: var(--gold);
            border: none;
            border-radius: 50px;
            padding: 18px 50px;
            font-size: 1.3rem;
            font-weight: bold;
            cursor: pointer;
            transition: all 0.3s ease;
            font-family: 'Cinzel', serif;
            letter-spacing: 1px;
            text-transform: uppercase;
            box-shadow:
                    0 5px 20px rgba(0, 0, 0, 0.5),
                    0 0 10px rgba(139, 69, 19, 0.3);
            position: relative;
            overflow: hidden;
        }

        .start-button:hover {
            transform: translateY(-3px);
            box-shadow:
                    0 8px 25px rgba(0, 0, 0, 0.6),
                    0 0 15px rgba(212, 167, 106, 0.4);
            background: linear-gradient(135deg,
            #a0522d 0%,
            #cd853f 50%,
            #a0522d 100%);
        }

        .start-button::after {
            content: '⚔️';
            position: absolute;
            right: 20px;
            top: 50%;
            transform: translateY(-50%);
            font-size: 1.2rem;
        }

        /* Сообщение об ошибке */
        .error-message {
            background: rgba(139, 0, 0, 0.3);
            border: 1px solid var(--danger);
            border-radius: 8px;
            padding: 15px;
            margin-top: 20px;
            color: #ff6b6b;
            text-align: center;
            animation: fadeIn 0.5s ease;
            display: none;
        }

        .error-message.show {
            display: block;
        }

        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(-10px); }
            to { opacity: 1; transform: translateY(0); }
        }

        /* Блок с правилами */
        .rules-section {
            background: rgba(20, 15, 10, 0.6);
            border: 1px solid var(--stone);
            border-radius: 8px;
            padding: 20px;
            margin-top: 30px;
            font-size: 0.9rem;
            color: var(--bronze);
        }

        .rules-title {
            color: var(--gold);
            margin-bottom: 10px;
            display: flex;
            align-items: center;
            gap: 10px;
        }

        /* Адаптивность */
        @media (max-width: 768px) {
            .welcome-container {
                padding: 25px;
            }

            .header h1 {
                font-size: 2.2rem;
            }

            .story-section {
                padding: 20px;
            }

            .name-form-section {
                padding: 20px;
            }

            .name-input {
                padding: 15px 15px 15px 45px;
                font-size: 1.1rem;
            }

            .start-button {
                padding: 15px 40px;
                font-size: 1.1rem;
            }
        }

        @media (max-width: 480px) {
            body {
                padding: 10px;
            }

            .welcome-container {
                padding: 20px;
            }

            .header h1 {
                font-size: 1.8rem;
            }

            .subtitle {
                font-size: 1rem;
            }

            .story-text {
                font-size: 1rem;
            }
        }
    </style>
</head>
<body>
<div class="welcome-container">
    <!-- Заголовок -->
    <div class="header">
        <h1><i class="fas fa-dungeon"></i> Побег из Подземелья</h1>
        <p class="subtitle">Добро пожаловать, отважный путник!</p>
    </div>

    <!-- Предыстория -->
    <div class="story-section">
        <h2 class="story-title"><i class="fas fa-scroll"></i> Предыстория</h2>
        <div class="story-text">
            <p>Год 1347 от Рождения Второго Солнца. Вы — наёмник, чья удача, казалось, закончилась вместе с последним
                золотым в кошельке. Отчаявшись, вы приняли заказ от таинственного незнакомца в капюшоне —
                найти древний артефакт, спрятанный в заброшенных катакомбах под замком Лорда Мрака.</p>

            <p>Ночью, под покровом тумана, вы проникли в подземелье. Но удача снова отвернулась от вас —
                ловушка сработала, и вы потеряли сознание. Очнулись уже в тёмной камере, без оружия и снаряжения,
                с одной лишь целью — <strong>выбраться живым</strong>.</p>

            <p>Теперь ваша судьба зависит только от ваших решений. Каждый выбор может привести к свободе...
                или стать последним в вашей жизни.</p>

        </div>
    </div>

    <!-- Форма ввода имени -->
    <div class="name-form-section">
        <h2 class="name-form-title"><i class="fas fa-user-helmet-safety"></i> Назови себя, путник</h2>

        <form action="welcome" method="post" id="playerForm">
            <div class="name-input-container">
                <input type="text"
                       name="playerName"
                       class="name-input"
                       placeholder="Введите ваше имя или прозвище"
                       maxlength="20"
                       required
                       autocomplete="off">
            </div>

            <button type="submit" class="start-button">
                Начать приключение
            </button>

            <!-- Сообщение об ошибке -->
            <c:if test="${not empty error}">
                <div class="error-message show">
                    <i class="fas fa-exclamation-triangle"></i> ${error}
                </div>
            </c:if>
            <div id="errorMessage" class="error-message"></div>
        </form>
    </div>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        const form = document.getElementById('playerForm');
        const nameInput = document.querySelector('.name-input');
        const errorMessage = document.getElementById('errorMessage');

        // Фокус на поле ввода при загрузке
        nameInput.focus();

        // Валидация формы
        form.addEventListener('submit', function(e) {
            const name = nameInput.value.trim();

            // Очищаем предыдущую ошибку
            errorMessage.classList.remove('show');
            errorMessage.textContent = '';

            // Проверяем имя
            if (!name) {
                e.preventDefault();
                showError('Имя не может быть пустым!');
                return;
            }

            if (name.length < 2) {
                e.preventDefault();
                showError('Имя должно содержать хотя бы 2 символа!');
                return;
            }

            if (name.length > 20) {
                e.preventDefault();
                showError('Имя не должно превышать 20 символов!');
                return;
            }

            // Проверка на допустимые символы (кириллица, латиница, цифры, пробелы, дефисы)
            const validPattern = /^[A-Za-zА-Яа-яЁё0-9\s\-]+$/;
            if (!validPattern.test(name)) {
                e.preventDefault();
                showError('Имя содержит недопустимые символы! Можно использовать только буквы, цифры, пробелы и дефисы.');
                return;
            }

            // Если все проверки пройдены, можно добавить анимацию загрузки
            const submitButton = form.querySelector('.start-button');
            submitButton.disabled = true;
            submitButton.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Загрузка...';

            // Форма будет отправлена
        });

        function showError(message) {
            errorMessage.textContent = message;
            errorMessage.classList.add('show');

            // Анимация встряски для поля ввода
            nameInput.style.animation = 'none';
            setTimeout(() => {
                nameInput.style.animation = 'shake 0.5s ease';
            }, 10);

            // Фокус на поле ввода
            nameInput.focus();
            nameInput.select();
        }

        // Добавляем анимацию встряски
        const style = document.createElement('style');
        style.textContent = `
                @keyframes shake {
                    0%, 100% { transform: translateX(0); }
                    10%, 30%, 50%, 70%, 90% { transform: translateX(-5px); }
                    20%, 40%, 60%, 80% { transform: translateX(5px); }
                }
            `;
        document.head.appendChild(style);

        // Случайные факелы (декоративный эффект)
        const torchInterval = setInterval(() => {
            const torch = document.createElement('div');
            torch.style.cssText = `
                    position: fixed;
                    width: 100px;
                    height: 150px;
                    background: radial-gradient(circle at center,
                        rgba(255, 140, 0, 0.2) 0%,
                        rgba(255, 69, 0, 0.1) 40%,
                        transparent 70%);
                    pointer-events: none;
                    z-index: -1;
                    animation: torchFloat 3s ease-out forwards;
                `;

            const left = Math.random() * 100;
            const top = Math.random() * 100;
            torch.style.left = left + '%';
            torch.style.top = top + '%';

            document.body.appendChild(torch);

            setTimeout(() => {
                if (torch.parentNode) {
                    torch.parentNode.removeChild(torch);
                }
            }, 3000);
        }, 2000);

        // Останавливаем эффект при уходе со страницы
        window.addEventListener('beforeunload', () => {
            clearInterval(torchInterval);
        });

        // Добавляем CSS для плавающих факелов
        const torchStyle = document.createElement('style');
        torchStyle.textContent = `
                @keyframes torchFloat {
                    0% {
                        opacity: 0;
                        transform: translateY(0) scale(0.5);
                    }
                    10% { opacity: 0.7; }
                    90% { opacity: 0.2; }
                    100% {
                        opacity: 0;
                        transform: translateY(-100px) scale(1.2);
                    }
                }
            `;
        document.head.appendChild(torchStyle);
    });
</script>
</div>
</body>
</html>