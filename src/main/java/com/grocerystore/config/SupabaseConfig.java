package com.grocerystore.config;

/**
 * Настройки подключения к Supabase.
 * ВАЖНО: заменить SUPABASE_URL и SUPABASE_KEY на свои значения из
 * Supabase Dashboard -> Project Settings -> API.
 * Используется anon public key (не service_role!).
 */
public class SupabaseConfig {

    public static final String SUPABASE_URL = "https://qxwjlswpeesbwppipjfv.supabase.co";
    public static final String SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InF4d2psc3dwZWVzYndwcGlwamZ2Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODMwNTkzMTUsImV4cCI6MjA5ODYzNTMxNX0.S6P1YyY5UjJOKkW4qesOeFmvVKRU_TFoXUTgXb1Nm1M";

    public static final String REST_URL = SUPABASE_URL + "/rest/v1/";
}
