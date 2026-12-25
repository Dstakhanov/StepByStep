# StepByStep

Мобильное приложение для Android на Kotlin для пошагового ведения проектов: добавляйте проекты и отслеживайте, что двигает их вперёд, а что замедляет.

## Суть

Каждый проект описывается:
- **именем**,
- **кратким описанием**,
- **количеством задач, необходимых для завершения** (целевой прогресс).

В проект добавляются «решённые задачи», выбранные из общего справочника задач. Каждая задача в справочнике имеет знак влияния:
- **(+)** — двигает прогресс вперёд (+1),
- **(−)** — замедляет (−1).

Прогресс проекта вычисляется как сумма знаков добавленных к нему задач и отображается прогресс-баром на главном экране.

## Экраны

### 1. Главный экран — список проектов
- Список карточек проектов: имя, прогресс-бар, текущее значение / цель.
- **FAB «+»** внизу справа — добавление нового проекта.
- **Свайп вправо** — удаление проекта (со Snackbar-подтверждением).
- **Тап** по карточке — открытие проекта на редактирование.
- В верхнем меню — кнопка перехода к **общему списку задач**.

### 2. Карточка проекта
- Поля: имя, описание, цель (число задач для завершения).
- Блок **«Решённые задачи»** — список добавленных в проект задач:
  - иконка (+) или (−),
  - дата и время добавления,
  - имя задачи,
  - кнопка удаления.
- Кнопка **«Добавить»** открывает диалог выбора задачи из общего списка. При добавлении задачи прогресс проекта автоматически меняется на +1 или −1 (в зависимости от её эффекта).

### 3. Общий список задач
- Доступ через кнопку в шапке главного экрана.
- Список всех задач: иконка эффекта и имя.
- **FAB «+»** — создать задачу.
- **Свайп вправо** — удалить.
- **Тап** — редактировать.

### 4. Карточка задачи
- Имя задачи.
- Переключатель эффекта: **+1 (двигает)** или **−1 (замедляет)**.

## Технологии

- **Kotlin**
- **Android SDK** (minSdk 26, targetSdk 34)
- **SQLite** — локальная база через `SQLiteOpenHelper` (без сторонних ORM).
- **AndroidX** + **Material Components 3**
- **RecyclerView** + `ItemTouchHelper` (свайп для удаления)
- **ViewBinding**

## Структура базы данных (SQLite)

Файл: `stepbystep.db` (создаётся при первом запуске).

```
projects(
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  name TEXT NOT NULL,
  description TEXT,
  target_count INTEGER NOT NULL DEFAULT 0
)

tasks(
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  name TEXT NOT NULL,
  effect INTEGER NOT NULL DEFAULT 1   -- +1 или -1
)

project_tasks(
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  project_id INTEGER NOT NULL,
  task_id INTEGER NOT NULL,
  task_name TEXT NOT NULL,   -- снимок имени на момент добавления
  effect INTEGER NOT NULL,   -- снимок эффекта
  added_at INTEGER NOT NULL, -- timestamp в миллисекундах
  FOREIGN KEY(project_id) REFERENCES projects(id) ON DELETE CASCADE,
  FOREIGN KEY(task_id)   REFERENCES tasks(id)    ON DELETE CASCADE
)
```

Прогресс проекта вычисляется на лету:
`SELECT COALESCE(SUM(effect), 0) FROM project_tasks WHERE project_id = ?`.

## Структура проекта

```
app/
└── src/main/
    ├── AndroidManifest.xml
    ├── java/com/stepbystep/app/
    │   ├── MainActivity.kt              — список проектов
    │   ├── ProjectEditActivity.kt       — карточка проекта
    │   ├── TasksListActivity.kt         — общий список задач
    │   ├── TaskEditActivity.kt          — карточка задачи
    │   ├── adapters/
    │   │   ├── ProjectsAdapter.kt
    │   │   ├── TasksAdapter.kt
    │   │   └── ProjectTasksAdapter.kt
    │   ├── db/
    │   │   ├── DbHelper.kt              — SQLiteOpenHelper
    │   │   └── Repository.kt            — CRUD-операции
    │   └── model/
    │       ├── Project.kt
    │       ├── Task.kt
    │       └── ProjectTask.kt
    └── res/
        ├── layout/                      — activity_*.xml, item_*.xml
        ├── drawable/                    — векторные иконки
        ├── menu/                        — menu_main.xml, menu_project_edit.xml
        ├── mipmap-anydpi-v26/           — адаптивная иконка приложения
        └── values/                      — strings, colors, themes
```

## Сборка

Требуется:
- Android Studio (Giraffe или новее) или Android SDK + JDK 17,
- Android Gradle Plugin **8.5.2**, Kotlin **1.9.24**.

```bash
./gradlew assembleDebug
```

APK будет в `app/build/outputs/apk/debug/`.

> Wrapper JAR (`gradle/wrapper/gradle-wrapper.jar`) в репозиторий не включён.
> Сгенерируйте его командой `gradle wrapper --gradle-version 8.7` либо
> откройте проект в Android Studio — она создаст wrapper автоматически.

## Лицензия

MIT.
