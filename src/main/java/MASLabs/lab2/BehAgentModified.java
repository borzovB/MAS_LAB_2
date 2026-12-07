package MASLabs.lab2;

// Импортируем базовый класс агента платформы JADE
import jade.core.Agent;

// Импортируем классы моделей поведения
import jade.core.behaviours.SimpleBehaviour;   // Базовое поведение
import jade.core.behaviours.CyclicBehaviour;   // Циклическое поведение (ограниченное число итераций)
import jade.core.behaviours.OneShotBehaviour;  // Одноразовое поведение

// Класс с описанием поведения агента и создание самого агента, с ограниченным циклическим поведением

public class BehAgentModified extends Agent {

//Метод setup() - точка входа активности прикладного агента
//Вызывается платформой JADE ровно один раз после того, как агент:
//      1) создан (выполнен конструктор);
//      2) получил идентификатор AID - Agent Identifier (Идентификатор агента);
//      3) зарегистрировался у AMS - Agent Management System (Система управления агентами);
//      4) перешел в состояние AP_ACTIVE

    @Override
    protected void setup(){

        System.out.println("Агент BehAgentModified запущен. Имя: " + getAID().getName());

        // Создаем новое поведение

        // Создаем анонимный подкласс SimpleBehaviour прямо в методе setup().
        // Передаем в конструктор ссылку на текущего агента (this), чтобы
        // поведение могло обращаться к методам addBehaviour() и block().

        SimpleBehaviour mainBehaviour = new SimpleBehaviour(this) {

            // Поле-счетчик шагов выполнения поведения.
            // Важно: поведение не сохраняет данные в стеке, поэтому все
            // переменные должны храниться в полях объекта Behaviour

            private int step = 0;

            // Флаг завершения поведения. Используется методом done() для
            // сообщения планировщику, что поведение выполнено

            private boolean finished = false;

            // Максимальное количество шагов
            private final int maxSteps = 5;


            //  Метод action() - содержит основную логику поведения
            //  Планировщик JADE вызывает его по очереди для всех активных
            //  поведений агента

            @Override
            public void action() {

                // Увеличиваем счетчик шагов на каждом вызове action().
                step++;

                // Выводим текущий шаг в консоль согласно спецификации варианта:
                // "Hi! Step <номер шага>!"
                System.out.println("Hi! Step " + step + "!");

                // CyclicBehaviour запускается на шаге 1
                // родительского SimpleBehaviour

                if (step == 1){
                    System.out.println("  --> Запуск CyclicBehaviour");

                    // Динамически добавляем новое поведение агенту

                    addBehaviour(new CyclicBehaviour(BehAgentModified.this){

                        // Метод action() циклического поведения
                        // Вызывается планировщиком бесконечно, пока поведение
                        // не будет удалено из очереди вручную

                        // Счетчик шагов циклического поведения
                        // В базовой версии такого поля не было, так как поведение
                        // выполнялось бесконечно

                        private int cyclicStep = 0;

                        // Максимальное количество шагов для циклического поведения

                        private final int maxCyclicSteps = 10;

                        @Override
                        public void action(){

                            // Метод block(long) переводит поведение в состояние
                            // ожидания на указанный промежуток времени (в миллисекундах)

                            // Увеличиваем счетчик шагов циклического поведения.
                            cyclicStep++;

                            // Выводим сообщение с указанием прогресса:
                            // "Cyclic step!!! (шаг N/10)"
                            System.out.println("  [Cyclic] Cyclic step!!! (шаг "
                                    + cyclicStep + "/" + maxCyclicSteps + ")");

                            // Если достигли лимита, удаляем это поведение из агента
                            if (cyclicStep >= maxCyclicSteps) {
                                System.out.println("  [Cyclic] Лимит достигнут, поведение удаляется.");
                                BehAgentModified.this.removeBehaviour(this);

                                // Теперь все поведения завершены,
                                // можно безопасно уничтожить агента
                                System.out.println("  --> Все поведения завершены, агент уничтожается.");
                                BehAgentModified.this.doDelete();
                            } else {
                                // Метод block(long) переводит поведение в состояние
                                // ожидания на указанный промежуток времени (в миллисекундах)
                                block(5000);
                            }

                        }

                    });

                }

                // OneShotBehaviour запускается на шаге 3

                if (step == 3) {
                    System.out.println("  --> Запуск OneShotBehaviour");

                    // Добавляем одноразовое поведение агенту.
                    addBehaviour(new OneShotBehaviour(BehAgentModified.this) {


                        //  Метод action() одноразового поведения
                        //  Будет вызван планировщиком ровно один раз

                        @Override
                        public void action() {
                            // Выводим сообщение: "One text"
                            System.out.println("  [OneShot] One text");

                            // По варианту задания время ожидания 1000 мс
                            block(1000);
                        }
                        // Примечание: метод done() не переопределяется
                        // В классе OneShotBehaviour он всегда возвращает true,
                        // что обеспечивает выполнение ровно один раз
                    });
                }

                // Проверка завершения основного поведения после 5 шагов

                if (step >= maxSteps) {
                    finished = true;
                    System.out.println("SimpleBehaviour завершил работу после "
                            + maxSteps + " шагов.");
                }

                // Задержка между шагами основного поведения
                // время ожидания 5000 мс (5 секунд).
                block(5000);

            }

            //  Метод done() - сообщает планировщику, завершено ли поведение

            @Override
            public boolean done() {
                return finished;
            }
        };

        // Добавляем основное поведение агенту

        addBehaviour(mainBehaviour);

    }

    //  Метод takeDown() - вызывается платформой при уничтожении агента
    //  (переходе в состояние AP_DELETED)

    @Override
    protected void takeDown() {
        System.out.println("Агент BehAgentModified завершает работу.");
    }

}

