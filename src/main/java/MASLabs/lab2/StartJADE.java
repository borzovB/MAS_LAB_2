package MASLabs.lab2;

// Импортируем главный загрузочный класс платформы JADE
import jade.Boot;

// Импортируем классы поведений из JADE
import jade.core.behaviours.*;

public class StartJADE {

    // Метод запуска агентов

    public static void main(String[] args) {
        System.out.println("=== Лабораторная работа №2. Вариант 1 ===\n");

        // Выводим иерархию классов поведений JADE
        establish_hierarchy_behavior();

        System.out.println("\n=== Запуск платформы JADE ===\n");
        System.out.println("Будут запущены два агента:");
        System.out.println("  1. BehAgent (базовая версия, CyclicBehaviour работает бесконечно)");
        System.out.println("  2. BehAgentModified (CyclicBehaviour завершается после 10 шагов)\n");

        // Аргументы командной строки для JADE
        // -gui - запустить графический интерфейс RMA
        // BehAgent - создать первого агента
        // BehAgentModified - создать второго агента

        // Запускаем каждый из агентов отдельно

        String[] jadeArgs = {
                "-gui",
                //"BehAgent:MASLabs.lab2.BehAgent",
                "BehAgentModified:MASLabs.lab2.BehAgentModified"
        };

        // Запуск платформы
        // Этот метод блокирует выполнение до остановки платформы
        Boot.main(jadeArgs);
    }

    // Метод для программного вывода иерархии классов поведений JADE
    // с использованием Java Reflection API (метод Class.getSuperclass())

    private static void establish_hierarchy_behavior(){

        System.out.println("=== Программный анализ иерархии поведений JADE ===\n");

        // Выводим базовый класс
        Class<?> baseClass = Behaviour.class;
        System.out.println(baseClass.getSimpleName() + " (Абстрактный базовый класс)");

        // Массив прямых наследников Behaviour (берем из API JADE)
        Class<?>[] directChildren = {
                SimpleBehaviour.class,
                OneShotBehaviour.class,
                CyclicBehaviour.class,
                CompositeBehaviour.class
        };

        // Проходим по прямым наследникам и выводим их связь с родителем
        for (int i = 0; i < directChildren.length; i++) {
            Class<?> child = directChildren[i];
            // Программно получаем имя родительского класса через рефлексию
            String parentName = child.getSuperclass().getSimpleName();
            boolean isLast = (i == directChildren.length - 1);
            String prefix = isLast ? "|-- " : "|-- ";

            System.out.println(prefix + child.getSimpleName() + " (наследуется от " + parentName + ")");

            // Если это составное поведение (CompositeBehaviour), выводим его вложенные классы
            if (child.equals(CompositeBehaviour.class)) {
                Class<?>[] compositeChildren = {
                        SequentialBehaviour.class,
                        ParallelBehaviour.class,
                        FSMBehaviour.class
                };

                for (int j = 0; j < compositeChildren.length; j++) {
                    Class<?> compChild = compositeChildren[j];
                    String compParentName = compChild.getSuperclass().getSimpleName();
                    boolean isLastComp = (j == compositeChildren.length - 1);
                    String compPrefix = isLastComp ? "    |-- " : "    |-- ";

                    System.out.println(compPrefix + compChild.getSimpleName() + " (наследуется от " + compParentName + ")");
                }
            }
        }

        System.out.println("\n=== Анализ завершен ===");

    }
}

