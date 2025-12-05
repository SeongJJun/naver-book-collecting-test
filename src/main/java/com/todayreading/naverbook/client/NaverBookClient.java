package com.todayreading.naverbook.client;

import com.todayreading.naverbook.config.NaverBookApiProperties;
import com.todayreading.naverbook.dto.NaverBookSearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * 네이버 책 검색 API를 호출하는 클라이언트입니다.
 * <p>
 * {@link RestClient}와 {@link NaverBookApiProperties}를 사용해
 * 동기 방식으로 /v1/search/book.json 엔드포인트를 호출합니다.
 *
 * @author 박성준
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class NaverBookClient {

  private final RestClient naverBookRestClient;
  private final NaverBookApiProperties naverBookApiProperties;

  /**
   * 네이버 책 검색 API를 호출합니다.
   * <p>
   * {@code display}, {@code start}, {@code sort}가 {@code null}인 경우
   * {@link NaverBookApiProperties.SearchProperties}에 정의된 기본값을 사용합니다.
   *
   * @param query   검색어 (필수, 네이버 API의 {@code query} 파라미터에 매핑)
   * @param display 한 번에 가져올 결과 개수 (null이면 설정값 사용)
   * @param start   시작 인덱스 (null이면 1 사용)
   * @param sort    정렬 기준(sim, date) (null이면 설정값 사용)
   * @return 네이버 책 검색 응답 전체를 담은 {@link NaverBookSearchResponse}
   */
  public NaverBookSearchResponse searchBooks(
      String query,
      Integer display,
      Integer start,
      String sort
  ) {
    int actualDisplay =
        (display != null) ? display : naverBookApiProperties.getSearch().getDisplay();
    int actualStart = (start != null) ? start : 1;
    String actualSort =
        (sort != null) ? sort : naverBookApiProperties.getSearch().getSort();

    return naverBookRestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/v1/search/book.json")
            .queryParam("query", query)
            .queryParam("display", actualDisplay)
            .queryParam("start", actualStart)
            .queryParam("sort", actualSort)
            .build())
        .retrieve()
        .body(NaverBookSearchResponse.class);
  }
}
