package com.keerthana.learningassistant.api;

import android.content.Context;
import com.keerthana.learningassistant.R;
import java.util.Collections;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LLMHelper {

    private static final String MODEL = "llama-3.3-70b-versatile";

    public interface LLMCallback {
        void onSuccess(String prompt, String response);
        void onFailure(String errorMessage);
    }

    public static void ask(Context context, String prompt, LLMCallback callback) {

        String apiKey = "Bearer " + context.getString(R.string.groq_api_key);

        LLMRequest request = new LLMRequest(
                MODEL,
                Collections.singletonList(
                        new LLMRequest.Message("user", prompt)
                )
        );

        LLMClient.getInstance().generateContent(apiKey, request)
                .enqueue(new Callback<LLMResponse>() {
                    @Override
                    public void onResponse(Call<LLMResponse> call,
                                           Response<LLMResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            String result = response.body().getResponseText();
                            callback.onSuccess(prompt, result);
                        } else {
                            callback.onFailure("API error: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<LLMResponse> call, Throwable t) {
                        callback.onFailure("Network error: " + t.getMessage());
                    }
                });
    }

    public static void getHint(Context context, String question, LLMCallback callback) {
        String prompt = "You are a helpful tutor for Australian SEAL exam preparation. "
                + "A student is stuck on this question: \"" + question + "\". "
                + "Give a short helpful hint (2-3 sentences) without giving away the answer. "
                + "Keep it simple and encouraging for a Year 6 student.";
        ask(context, prompt, callback);
    }

    public static void explainAnswer(Context context, String question,
                                     String correctAnswer, String studentAnswer,
                                     LLMCallback callback) {
        String prompt = "You are a helpful tutor for Australian SEAL exam preparation. "
                + "Question: \"" + question + "\". "
                + "The correct answer is: \"" + correctAnswer + "\". "
                + "The student answered: \"" + studentAnswer + "\". "
                + "Explain clearly why the correct answer is right in 2-3 sentences. "
                + "Be encouraging and keep it simple for a Year 6 student.";
        ask(context, prompt, callback);
    }

    public static void generateFlashcards(Context context, String topic,
                                          LLMCallback callback) {
        String prompt = "You are a tutor for Australian SEAL exam preparation. "
                + "Create exactly 3 flashcards for the topic: \"" + topic + "\". "
                + "Format your response exactly like this:\n"
                + "CARD 1\nQ: [question]\nA: [answer]\n\n"
                + "CARD 2\nQ: [question]\nA: [answer]\n\n"
                + "CARD 3\nQ: [question]\nA: [answer]\n"
                + "Keep language simple for a Year 6 Australian student.";
        ask(context, prompt, callback);
    }
}