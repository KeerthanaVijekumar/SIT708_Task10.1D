package com.keerthana.learningassistant.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface LLMApiService {

    @POST("openai/v1/chat/completions")
    Call<LLMResponse> generateContent(
            @Header("Authorization") String authorization,
            @Body LLMRequest request
    );
}