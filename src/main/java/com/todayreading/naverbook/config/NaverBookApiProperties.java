package com.todayreading.naverbook.config;

import java.time.Duration;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 네이버 책 검색 API 설정값.
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "naver.book")
public class NaverBookApiProperties {

  /**
   * 네이버 오픈 API 기본 URL (예: https://openapi.naver.com).
   */
  private String baseUrl;

  /**
   * X-Naver-Client-Id 헤더 값.
   */
  private String clientId;

  /**
   * X-Naver-Client-Secret 헤더 값.
   */
  private String clientSecret;

  /**
   * 검색 관련 설정.
   */
  private SearchProperties search = new SearchProperties();

  @Getter
  @Setter
  public static class SearchProperties {

    /**
     * 한 번의 요청에서 가져올 결과 개수 (1~100).
     */
    private int display = 100;

    /**
     * start 파라미터의 최대값.
     * (네이버 API 한계 내에서 안전하게 끊기 위한 용도)
     */
    private int maxStart = 1000;

    /**
     * 정렬 기준 (sim, date 등).
     */
    private String sort = "date";

    /**
     * 연속 호출 사이에 잠깐 쉬는 시간.
     */
    private long requestIntervalMs = 200L;

    /**
     * Duration 형태로도 쓰고 싶을 때 편하게 쓰는 헬퍼.
     */
    public Duration getRequestInterval() {
      return Duration.ofMillis(requestIntervalMs);
    }
  }
}
