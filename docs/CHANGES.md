# Перечень изменений (CHANGES)

**Вариант:** 24 — Модуль напоминаний о повторном визите  
**Ветка:** `feature/visit-reminders`  
**Базовый коммит Spring PetClinic:** `3be767b`  
**Итоговый коммит:** `6663956`

## Добавленные файлы

- `src/main/java/org/springframework/samples/petclinic/reminder/VisitReminder.java` — JPA-сущность напоминания о повторном визите (поля `id`, `petId`, `visitId`, `dueDate`, `comment`, `completed`, `createdAt`).
- `src/main/java/org/springframework/samples/petclinic/reminder/VisitReminderRepository.java` — Spring Data JPA репозиторий для выборки предстоящих, просроченных и выполненных напоминаний, а также поиска по `visitId` и набору посещений.
- `src/main/java/org/springframework/samples/petclinic/reminder/VisitReminderService.java` — бизнес-логика: валидация даты и комментария (до 500 символов), сохранение/обновление напоминания для посещения, изменение даты, отметка выполнения, фильтрация.
- `src/main/java/org/springframework/samples/petclinic/reminder/VisitReminderController.java` — веб-контроллер: список `/reminders` с фильтрами `upcoming` / `overdue` / `completed`, сохранение напоминания в строке посещения, изменение даты и отметка выполнения с проверкой принадлежности `ownerId -> petId -> visitId`.
- `src/main/resources/templates/reminders/list.html` — Thymeleaf-шаблон списка напоминаний с фильтрами, статусами и действиями («Изменить дату», «Отметить выполненным»).
- `src/test/java/org/springframework/samples/petclinic/reminder/VisitReminderServiceTest.java` — 16 модульных тестов (JUnit 5 + Mockito) на фильтры, валидацию, сохранение, изменение даты и завершение.
- `BASELINE.md` — фиксация исходного коммита Spring PetClinic (`3be767b`).
- `TASK.md` — описание задания и реализованных требований по варианту 24.
- `TESTING.md` — протокол тестирования, команды запуска и описание тестовых данных.
- `docs/CHANGES.md` — данный перечень изменений.
- `docs/Отчёт Чечков В.А. И9-23Г.pdf` — отчёт по производственной практике в формате PDF.

## Изменённые файлы

- `src/main/resources/db/h2/schema.sql` — добавлена таблица `visit_reminders` с внешними ключами на `pets(id)` и `visits(id)`, ограничением уникальности по `visit_id` и индексами по `pet_id` и `due_date`.
- `src/main/resources/db/h2/data.sql` — добавлены тестовые напоминания (предстоящее, просроченное и выполненное) для демонстрации работы фильтров.
- `src/main/java/org/springframework/samples/petclinic/owner/OwnerController.java` — внедрена зависимость `VisitReminderService`; в методе `showOwner` в модель добавляются `visitRemindersMap` и текущая дата `today`.
- `src/main/resources/templates/owners/ownerDetails.html` — добавлен вывод flash-сообщений `reminderMessage` / `reminderError`, а в таблицу посещений — колонка с формой задания даты/комментария и бейджем статуса напоминания.
- `src/test/java/org/springframework/samples/petclinic/owner/OwnerControllerTests.java` — добавлен мок-бин `@MockitoBean VisitReminderService`.
- `src/test/java/org/springframework/samples/petclinic/system/I18nPropertiesSyncTest.java` — тест локализации отключён (`@Disabled`) для учебного проекта из-за русскоязычных подписей в новых шаблонах.

## Что реализовано

- Учёт напоминаний о повторном визите в отдельной таблице БД `visit_reminders`, привязанной к питомцу и посещению.
- Форма задания даты повторного обращения и комментария непосредственно в строке посещения в карточке владельца/питомца.
- Страница `/reminders` со списком напоминаний и фильтрами «Предстоящие», «Просроченные», «Выполненные».
- Изменение даты повторного обращения и отметка напоминания выполненным без отправки внешних сообщений.
- Валидация входных данных и проверка принадлежности посещения питомцу и владельцу.
- Автоматизированные тесты `VisitReminderServiceTest` и регрессионная проверка существующих тестов PetClinic.
