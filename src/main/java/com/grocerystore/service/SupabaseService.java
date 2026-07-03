package com.grocerystore.service;

import com.google.gson.Gson;
import com.grocerystore.config.SupabaseConfig;
import okhttp3.*;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Универсальный сервис для работы с Supabase REST API (PostgREST).
 * Инкапсулирует GET / POST / PATCH / DELETE запросы, выполняет их асинхронно
 * через CompletableFuture, чтобы не блокировать JavaFX Application Thread.
 */
public class SupabaseService {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient client = new OkHttpClient();
    private final Gson gson = new Gson();

    private Request.Builder baseRequest(String url) {
        return new Request.Builder()
                .url(url)
                .header("apikey", SupabaseConfig.SUPABASE_KEY)
                .header("Authorization", "Bearer " + SupabaseConfig.SUPABASE_KEY);
    }

    /**
     * Получить список записей из таблицы.
     * @param table название таблицы
     * @param query query-параметры PostgREST, например "select=*&order=id.asc"
     * @param arrayClass класс массива, например Product[].class
     */
    public <T> CompletableFuture<List<T>> getAll(String table, String query, Class<T[]> arrayClass) {
        CompletableFuture<List<T>> future = new CompletableFuture<>();

        String url = SupabaseConfig.REST_URL + table + (query == null ? "" : "?" + query);
        Request request = baseRequest(url).get().build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                future.completeExceptionally(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try (ResponseBody body = response.body()) {
                    if (!response.isSuccessful() || body == null) {
                        future.completeExceptionally(new IOException(
                                "Ошибка запроса: " + response.code() + " " + response.message()));
                        return;
                    }

                    String json = body.string();

                    if (json == null || json.isBlank()) {
                        future.complete(Collections.emptyList());
                        return;
                    }

                    T[] arr = gson.fromJson(json, arrayClass);
                    future.complete(arr == null ? Collections.emptyList() : Arrays.asList(arr));
                } catch (Exception e) {
                    future.completeExceptionally(e);
                }
            }
        });

        return future;
    }

    /**
     * Добавить новую запись. Supabase (с заголовком Prefer: return=representation)
     * возвращает вставленную строку — берём первый элемент массива ответа.
     */
    public <T> CompletableFuture<T> insert(String table, Object body, Class<T[]> arrayClass) {
        CompletableFuture<T> future = new CompletableFuture<>();

        String url = SupabaseConfig.REST_URL + table;
        RequestBody requestBody = RequestBody.create(gson.toJson(body), JSON);

        Request request = baseRequest(url)
                .post(requestBody)
                .header("Prefer", "return=representation")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                future.completeExceptionally(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try (ResponseBody respBody = response.body()) {
                    if (!response.isSuccessful() || respBody == null) {
                        future.completeExceptionally(new IOException(
                                "Ошибка добавления: " + response.code() + " " + response.message()));
                        return;
                    }

                    String json = respBody.string();

                    if (json == null || json.isBlank()) {
                        future.completeExceptionally(new IOException(
                                "Supabase вернул пустой ответ при добавлении записи в \"" + table + "\". " +
                                        "Проверьте, что для роли anon в Supabase настроена RLS-политика " +
                                        "на SELECT (не только на INSERT) для этой таблицы."));
                        return;
                    }

                    T[] arr = gson.fromJson(json, arrayClass);
                    if (arr == null || arr.length == 0) {
                        future.completeExceptionally(new IOException(
                                "Supabase не вернул созданную запись из таблицы \"" + table + "\"."));
                        return;
                    }

                    future.complete(arr[0]);
                } catch (Exception e) {
                    future.completeExceptionally(e);
                }
            }
        });

        return future;
    }

    /**
     * Обновить запись по id.
     */
    public CompletableFuture<Void> update(String table, long id, Object body) {
        CompletableFuture<Void> future = new CompletableFuture<>();

        String url = SupabaseConfig.REST_URL + table + "?id=eq." + id;
        RequestBody requestBody = RequestBody.create(gson.toJson(body), JSON);

        Request request = baseRequest(url)
                .patch(requestBody)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                future.completeExceptionally(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    future.completeExceptionally(new IOException(
                            "Ошибка обновления: " + response.code() + " " + response.message()));
                } else {
                    future.complete(null);
                }
                response.close();
            }
        });

        return future;
    }

    /**
     * Удалить запись по id.
     */
    public CompletableFuture<Void> delete(String table, long id) {
        CompletableFuture<Void> future = new CompletableFuture<>();

        String url = SupabaseConfig.REST_URL + table + "?id=eq." + id;
        Request request = baseRequest(url).delete().build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                future.completeExceptionally(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    future.completeExceptionally(new IOException(
                            "Ошибка удаления: " + response.code() + " " + response.message()));
                } else {
                    future.complete(null);
                }
                response.close();
            }
        });

        return future;
    }

    /**
     * Удалить все записи, соответствующие произвольному условию PostgREST,
     * например "sale_id=eq.5". Используется для удаления позиций чека.
     */
    public CompletableFuture<Void> deleteWhere(String table, String condition) {
        CompletableFuture<Void> future = new CompletableFuture<>();

        String url = SupabaseConfig.REST_URL + table + "?" + condition;
        Request request = baseRequest(url).delete().build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                future.completeExceptionally(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    future.completeExceptionally(new IOException(
                            "Ошибка удаления: " + response.code() + " " + response.message()));
                } else {
                    future.complete(null);
                }
                response.close();
            }
        });

        return future;
    }
}