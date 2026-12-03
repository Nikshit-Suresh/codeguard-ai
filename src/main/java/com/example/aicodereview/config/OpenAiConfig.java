package com.example.aicodereview.config;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@Configuration
@ConditionalOnProperty(name = "ai.provider", havingValue = "openai")
public class OpenAiConfig {

    @Bean
    public OpenAIClient openAIClient(){
        return OpenAIOkHttpClient.fromEnv();
    }
}
