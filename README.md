# Продуктовый магазин — JavaFX + Supabase (REST API)

Учебное приложение для производственной практики (ПМ.01). Учёт товаров, клиентов
и продаж (чеков). Полный CRUD по всем трём сущностям.

## Архитектура

- **JavaFX** — интерфейс (TabPane: Товары / Клиенты / Продажи)
- **Supabase (PostgreSQL) через REST API** — хранилище данных, без локальной БД
- **OkHttp** — HTTP-клиент для запросов к Supabase
- **Gson** — сериализация/десериализация JSON
- **CompletableFuture** — асинхронные запросы, чтобы не блокировать интерфейс
- Слои: `model` → `dao` → `service` (SupabaseService — обёртка над REST) → `controller`

## Настройка Supabase

1. Зайти на https://supabase.com, создать проект.
2. Открыть **SQL Editor** → **New query**, вставить содержимое файла `sql/schema.sql` и выполнить.
   Это создаст таблицы `products`, `clients`, `sales`, `sale_items`, включит RLS с открытыми
   политиками (для учебного проекта) и добавит немного тестовых данных.
3. Открыть **Project Settings → API**, скопировать:
   - `Project URL`
   - `anon public` ключ
4. Вставить их в файл
   `src/main/java/com/grocerystore/config/SupabaseConfig.java`:

```java
public static final String SUPABASE_URL = "https://ВАШ_ПРОЕКТ.supabase.co";
public static final String SUPABASE_KEY = "ВАШ_ANON_KEY";
```

## Запуск

Нужны JDK 17+ и Maven.

```bash
mvn clean javafx:run
```

Либо открыть проект в IntelliJ IDEA и запустить `MainApp.java` (при условии, что
JavaFX SDK подключён к module path — проще всего через `mvn javafx:run`).

## Структура проекта

```
src/main/java/com/grocerystore/
  MainApp.java                 — точка входа
  config/SupabaseConfig.java   — URL и ключ Supabase
  model/                       — Product, Client, Sale, SaleItem
  service/SupabaseService.java — универсальные GET/POST/PATCH/DELETE запросы
  dao/                         — ProductDAO, ClientDAO, SaleDAO
  controller/                  — контроллеры для каждой вкладки (полный CRUD)
src/main/resources/com/grocerystore/
  fxml/                        — main.fxml, products.fxml, clients.fxml, sales.fxml
  css/style.css                — стили
sql/schema.sql                 — SQL-схема для Supabase
```

## Функционал

- **Товары**: список, поиск по названию, добавление, редактирование, удаление
- **Клиенты**: список, поиск по ФИО, добавление, редактирование, удаление
- **Продажи**: список чеков (клиент, дата, сумма), создание нового чека (выбор
  клиента + добавление товаров с количеством, автоподсчёт суммы), просмотр состава
  чека, удаление чека (позиции удаляются каскадно на уровне БД)

## Возможные доработки для отчёта

- Списание товара со склада при создании чека (уменьшение `quantity` в `products`)
- Отчёт по выручке за период
- Сортировка и фильтрация по категориям товаров
