# TASK.md — вариант 24

## Формулировка задания

Модуль напоминаний о повторном визите. При просмотре посещения сотрудник задаёт дату повторного обращения и комментарий. Модуль сохраняет напоминание со ссылкой на питомца и посещение. Создать список напоминаний с фильтрами «Предстоящие», «Просроченные» и «Выполненные». Сотрудник может изменить дату или отметить напоминание выполненным. Отправка сообщений не требуется; результат отображается внутри приложения.

## Ветка и итоговый коммит

- Ветка: `feature/visit-reminders`
- Базовый коммит Spring PetClinic: `3be767b`
- Итоговый коммит: `6663956`

## Реализованные требования

1. Отдельная таблица БД `visit_reminders` (`pet_id`, `visit_id`, `due_date`, `comment`, `completed`, `created_at`).
2. Форма задания даты и комментария в строке посещения на странице владельца.
3. Список напоминаний `/reminders` с фильтрами:
   - `?filter=upcoming` — предстоящие;
   - `?filter=overdue` — просроченные;
   - `?filter=completed` — выполненные.
4. Изменение даты повторного обращения (`POST /reminders/{id}/date`).
5. Отметка напоминания выполненным (`POST /reminders/{id}/complete`).
6. Валидация ввода: дата обязательна, комментарий 1..500 символов, проверка связи `ownerId -> petId -> visitId`.
7. Отправка внешних сообщений не выполняется — результат отображается внутри приложения.
8. Существующие функции PetClinic (владельцы, питомцы, посещения, ветеринары) не нарушены.

## Пакеты и файлы

- `org.springframework.samples.petclinic.reminder`
  - `VisitReminder.java`
  - `VisitReminderRepository.java`
  - `VisitReminderService.java`
  - `VisitReminderController.java`
- `src/main/resources/templates/reminders/list.html`
- `src/main/resources/templates/owners/ownerDetails.html`
- `src/main/resources/db/h2/schema.sql`
- `src/main/resources/db/h2/data.sql` — тестовые данные
- `src/test/java/.../reminder/VisitReminderServiceTest.java` — модульные тесты
- `TESTING.md` — протокол тестирования
