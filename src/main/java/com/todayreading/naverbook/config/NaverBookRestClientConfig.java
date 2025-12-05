package com.todayreading.naverbook.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * 네이버 책 검색 API 호출용 RestClient 설정.
 */
@Configuration
@RequiredArgsConstructor
public class NaverBookRestClientConfig {

  private final NaverBookApiProperties naverBookApiProperties;

  @Bean
  public RestClient naverBookRestClient(RestClient.Builder builder) {
    return builder
        .baseUrl(naverBookApiProperties.getBaseUrl())
        .defaultHeader("X-Naver-Client-Id", naverBookApiProperties.getClientId())
        .defaultHeader("X-Naver-Client-Secret", naverBookApiProperties.getClientSecret())
        .build();
  }
}
