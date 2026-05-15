package com.ort.prep.ai;

import android.util.Log;
import org.json.JSONObject;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class DeepSeekClient {

    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";


    public interface Callback {
        void onResult(String response);
        void onError(String error);
    }

    public static void getRecommendation(String weakTopics, float percent, Callback callback) {
        OkHttpClient client = new OkHttpClient();

        String prompt = "Ученик готовится к ОРТ (Кыргызстан). " +
                "Результат теста: " + (int) percent + "%. " +
                "Слабые темы: " + weakTopics + ". " +
                "Дай краткую рекомендацию на русском языке, 2-3 предложения.";

        String json = "{"
                + "\"model\": \"llama-3.3-70b-versatile\","
                + "\"messages\": [{\"role\": \"user\", \"content\": \"" + prompt + "\"}],"
                + "\"max_tokens\": 200"
                + "}";

        RequestBody body = RequestBody.create(json, MediaType.get("application/json"));

        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("DeepSeek", "Ошибка соединения: " + e.getMessage());
                callback.onError(e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                Log.d("DeepSeek", "Ответ сервера: " + responseBody);
                try {
                    JSONObject jsonObj = new JSONObject(responseBody);

                    if (jsonObj.has("error")) {
                        String errorMsg = jsonObj.getJSONObject("error").getString("message");
                        Log.e("DeepSeek", "Ошибка API: " + errorMsg);
                        callback.onError(errorMsg);
                        return;
                    }

                    String text = jsonObj
                            .getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content");

                    callback.onResult(text);
                } catch (Exception e) {
                    Log.e("DeepSeek", "Ошибка парсинга: " + e.getMessage());
                    callback.onError("Ошибка парсинга: " + e.getMessage());
                }
            }
        });
    }
}