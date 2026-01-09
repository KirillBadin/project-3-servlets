package service;

import model.QuestStep;
import model.PlayerState;
import java.util.*;

public class QuestService {
    private final Map<String, QuestStep> steps = new HashMap<>();

    public QuestService() {
        initSteps();
    }

    private void initSteps() {
        // 1. Стартовая комната
        steps.put("start", new QuestStep("start",
                "Вы просыпаетесь в затемнённой комнате. Голова гудит, воспоминания смутны. " +
                        "Вы лежите на холодном каменном полу. Единственный источник света — тусклый луч из-под двери прямо перед вами. " +
                        "Слева, в стене, вы замечаете небольшое зарешеченное окно на уровне пола.",
                Map.of(
                        "Подойти и попробовать открыть дверь", "door_initial",
                        "Исследовать окно в стене", "window_initial",
                        "Осмотреться по сторонам в самой комнате", "inspect_room"
                ), null, null, false));

        // 2. Дверь (первый подход)
        steps.put("door_initial", new QuestStep("door_initial",
                "Дверь заперта, но неплотно притворена. В щель виден коридор, освещённый горящими факелами. " +
                        "На полу перед дверью лежит смятый клочок пергамента. На нём всего два слова: **\"Не кричи\"**. " +
                        "Вдалеке слышны неясные шаги.",
                Map.of(
                        "Тихо протиснуться в коридор и пойти НАЛЕВО", "hall_guarded",
                        "Тихо протиснуться в коридор и пойти НАПРАВО", "storage_room",
                        "Кричать о помощи", "bad_end_noise"
                ), null, null, false));

        // 3. Окно (первый подход)
        steps.put("window_initial", new QuestStep("window_initial",
                "Подползая к окну, вы видите, что решетка шатается. За окном — сырая узкая каменная шахта, уходящая вверх. " +
                        "Рядом с окном, в пыли, вы нащупываете небольшой **ржавый ключ**.",
                Map.of(
                        "Попробовать оторвать решётку и лезть в шахту", "bad_end_shaft",
                        "Вернуться к двери (подобрать ключ)", "door_unlocked"
                ), null, Map.of("Вернуться к двери (подобрать ключ)", "key"), false));

        // 4. Дверь открыта (есть ключ)
        steps.put("door_unlocked", new QuestStep("door_unlocked",
                "Ключ подходит! Дверь тихо открывается. Вы в коридоре с факелами. " +
                        "Налево слышны шаги, направо — тишина.",
                Map.of(
                        "Пойти НАЛЕВО (слышны шаги)", "hall_guarded",
                        "Пойти НАПРАВО (тишина)", "storage_room"
                ), null, null, false));

        // 5. Кладовая
        steps.put("storage_room", new QuestStep("storage_room",
                "Вы крадётесь по тёмному коридору. Он приводит к небольшой кладовой. " +
                        "На столе лежит связка старых ключей и горит **масляная лампа**. " +
                        "На стене нацарапано: \"Он боится света\".",
                Map.of(
                        "Взять лампу и вернуться к развилке", "corridor_with_lamp",
                        "Взять лампу и пойти дальше", "dark_tunnel",
                        "Проигнорировать лампу и пойти дальше", "dark_tunnel_no_lamp"
                ), null, Map.of(
                "Взять лампу и вернуться к развилке", "lamp",
                "Взять лампу и пойти дальше", "lamp"
        ), false));

        // 6. Осмотр комнаты
        steps.put("inspect_room", new QuestStep("inspect_room",
                "Внимательно осмотрев комнату, вы находите под соломой старую **карту подземелья**. " +
                        "Теперь вы знаете планировку этого уровня.",
                Map.of(
                        "Идти к двери", "door_initial",
                        "Осмотреть окно внимательнее", "window_with_knowledge"
                ), null, Map.of("Осмотреть окно внимательнее", "knowledge"), false));

        // 7. Окно со знанием карты
        steps.put("window_with_knowledge", new QuestStep("window_with_knowledge",
                "Благодаря карте вы понимаете, что шахта — это ловушка, ведущая в тупик. " +
                        "Но вы всё равно можете взять **ржавый ключ**, лежащий у окна.",
                Map.of("Вернуться к двери (я знаю о ловушке)", "door_unlocked_smart"),
                null, Map.of("Вернуться к двери (я знаю о ловушке)", "key"), false));

        // 8. Дверь открыта (умный путь)
        steps.put("door_unlocked_smart", new QuestStep("door_unlocked_smart",
                "С картой в голове вы выходите в коридор. Вы знаете, что налево — страж, " +
                        "а направо — кладовая с полезными предметами.",
                Map.of(
                        "Пойти НАЛЕВО (я знаю о страже)", "hall_guarded_smart",
                        "Пойти НАПРАВО (я знаю о кладовой)", "storage_room"
                ), null, null, false));

        // 9. Зал со стражем (обычный)
        steps.put("hall_guarded", new QuestStep("hall_guarded",
                "Вы выходите в просторный зал. Посреди него на троне сидит спящий страж в ржавых доспехах. " +
                        "За его спиной виден выход — большая дубовая дверь. " +
                        "Страж крепко сжимает в руке сияющий **голубой кристалл**.",
                Map.of(
                        "Попробовать вытащить кристалл из руки стража", "bad_end_crystal",
                        "Обойти стража и попробовать открыть дверь", "final_door_no_key",
                        "Вернуться назад", "door_unlocked"
                ), null, null, false));

        // 10. Зал со стражем (умный)
        steps.put("hall_guarded_smart", new QuestStep("hall_guarded_smart",
                "Благодаря карте вы знаете о страже. На карте рядом с ним написано: \"Боится света\".",
                Map.of(
                        "Использовать знание о страже", "hall_guarded_prepared",
                        "Попробовать вытащить кристалл", "bad_end_crystal"
                ), null, null, false));

        // 11. Подготовка в зале
        steps.put("hall_guarded_prepared", new QuestStep("hall_guarded_prepared",
                "У вас есть лампа, и вы знаете, что страж боится света.",
                Map.of(
                        "Осветить лицо стража лампой", "hall_escape",
                        "Вернуться за лампой", "storage_room"
                ), Map.of("lamp", true), null, false));

        // 12. Побег из зала
        steps.put("hall_escape", new QuestStep("hall_escape",
                "Вы ослепляете стража лампой и подбегаете к двери.",
                Map.of(
                        "Открыть дверь ключом", "good_end_freedom",
                        "Попытаться выбить дверь", "bad_end_caught"
                ), Map.of("key", true), null, false));

        // 13. Финальная дверь без ключа
        steps.put("final_door_no_key", new QuestStep("final_door_no_key",
                "Дверь заперта. Без ключа её не открыть.",
                Map.of(
                        "Попытаться выбить дверь", "bad_end_caught",
                        "Вернуться назад", "hall_guarded"
                ), null, null, false));

        // 14. Коридор с лампой
        steps.put("corridor_with_lamp", new QuestStep("corridor_with_lamp",
                "С лампой в руках вы возвращаетесь на развилку.",
                Map.of(
                        "Пойти налево к стражу", "hall_guarded",
                        "Осветить стены лампой", "hidden_path"
                ), null, null, false));

        // 15. Скрытый путь
        steps.put("hidden_path", new QuestStep("hidden_path",
                "Свет лампы выхватывает из темноты скрытый проход в стене.",
                Map.of("Пройти по скрытому ходу", "good_end_secret"),
                null, null, false));

        // 16. Темный туннель (с проверкой лампы)
        steps.put("dark_tunnel", new QuestStep("dark_tunnel",
                "За дверью — абсолютно тёмный сырой туннель. Без света здесь опасно.",
                Map.of(
                        "Идти вперёд с лампой", "good_end_tunnel",
                        "Идти на ощупь", "bad_end_dark"
                ), Map.of("lamp", true), null, false));

        // 17. Темный туннель без лампы
        steps.put("dark_tunnel_no_lamp", new QuestStep("dark_tunnel_no_lamp",
                "Без лампы в темноте не видно даже собственной руки.\n" +
                        "Это кажется крайне неразумным решением.",
                Map.of(
                        "Вернуться в кладовую", "storage_room",
                        "Все равно идти вперёд", "bad_end_dark"
                ), null, null, false));

        // КОНЦОВКИ
        steps.put("bad_end_noise", new QuestStep("bad_end_noise",
                "Из темноты появляется страж. Удар по голове — и вы теряете сознание.\n\n" +
                        "**Конец. Ваша любовь к шуму погубила вас.**",
                new HashMap<>(), null, null, true));

        steps.put("bad_end_shaft", new QuestStep("bad_end_shaft",
                "Вы карабкаетесь по шахте, но камень под ногой обваливается...\n\n" +
                        "**Конец. Ваше восхождение было недолгим.**",
                new HashMap<>(), null, null, true));

        steps.put("bad_end_crystal", new QuestStep("bad_end_crystal",
                "Кристалл выскальзывает из руки стража. Он просыпается, и его глаза вспыхивают красным светом!\n\n" +
                        "**Конец. Вы нашли источник силы, но не смогли им воспользоваться.**",
                new HashMap<>(), null, null, true));

        steps.put("bad_end_dark", new QuestStep("bad_end_dark",
                "Вы шагаете в темноту и проваливаетесь в яму.\n\n" +
                        "**Конец. Свет был бы полезен.**",
                new HashMap<>(), null, null, true));

        steps.put("bad_end_caught", new QuestStep("bad_end_caught",
                "Шум будит стража. Тяжёлая длань хватает вас...\n\n" +
                        "**Конец. Выход был так близок.**",
                new HashMap<>(), null, null, true));

        steps.put("good_end_freedom", new QuestStep("good_end_freedom",
                "Ключ поворачивается! Дверь открывается, впуская свежий ночной воздух.\n\n" +
                        "**Поздравляем! Вы сбежали благодаря находчивости и подобранным предметам.**\n\n" +
                        "*Путь: Ключ + Лампа + Знание*",
                new HashMap<>(), null, null, true));

        steps.put("good_end_tunnel", new QuestStep("good_end_tunnel",
                "Лампа освещает путь. Туннель выводит вас к лестнице, ведущей на поверхность!\n\n" +
                        "**Поздравляем! Ваша осторожность (и лампа) спасли вас.**\n\n" +
                        "*Путь: Лампа*",
                new HashMap<>(), null, null, true));

        steps.put("good_end_secret", new QuestStep("good_end_secret",
                "Свет лампы показывает скрытую дверь. Вы выходите в старую часовню!\n\n" +
                        "**Поздравляем! Вы нашли тайный путь к спасению.**\n\n" +
                        "*Путь: Лампа + Внимательность*",
                new HashMap<>(), null, null, true));
    }

    public QuestStep getStep(String stepId) {
        return steps.get(stepId);
    }

    public QuestStep processChoice(PlayerState playerState, String choice) {
        if (playerState == null || choice == null) {
            System.out.println("ERROR: processChoice - playerState or choice is null");
            return null;
        }

        String currentStepId = playerState.getCurrentStepId();
        QuestStep currentStep = getStep(currentStepId);

        if (currentStep == null) {
            System.out.println("ERROR: Current step not found: " + currentStepId);
            return null;
        }

        if (!currentStep.getOptions().containsKey(choice)) {
            System.out.println("WARNING: Choice '" + choice + "' not found in step: " + currentStepId);
            return null;
        }

        String nextStepId = currentStep.getOptions().get(choice);

        // Специальные проверки для шагов, требующих предметы
        // Эти проверки должны выполняться в первую очередь
        if ("dark_tunnel".equals(currentStepId) && "Идти вперёд с лампой".equals(choice)) {
            if (!playerState.hasItem("lamp")) {
                nextStepId = "dark_tunnel_no_lamp";
            }
        }

        if ("hall_escape".equals(currentStepId) && "Открыть дверь ключом".equals(choice)) {
            if (!playerState.hasItem("key")) {
                nextStepId = "final_door_no_key";
            }
        }

        // Применяем эффекты выбора (добавляем предметы в инвентарь)
        applyEffects(playerState, currentStep, choice);

        // Устанавливаем следующий шаг
        playerState.setCurrentStepId(nextStepId);
        QuestStep nextStep = getStep(nextStepId);

        if (nextStep == null) {
            System.out.println("ERROR: Next step not found: " + nextStepId);
            return null;
        }

        return nextStep;
    }
    private void applyEffects(PlayerState playerState, QuestStep step, String choice) {
        if (step.getEffects() == null) return;

        String item = step.getEffects().get(choice);
        if (item == null) return;

        if (!playerState.hasItem(item)) {
            playerState.addToInventory(item);
        }
    }

    public boolean checkRequirements(PlayerState playerState, QuestStep step) {
        if (step.getRequirements() == null) return true;

        for (Map.Entry<String, Boolean> req : step.getRequirements().entrySet()) {
            if (req.getValue() && !playerState.hasItem(req.getKey())) {
                return false;
            }
        }
        return true;
    }
}