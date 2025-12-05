package com.todayreading.naverbook.collect;

import com.todayreading.naverbook.client.NaverBookClient;
import com.todayreading.naverbook.config.NaverBookApiProperties;
import com.todayreading.naverbook.dto.NaverBookItem;
import com.todayreading.naverbook.dto.NaverBookSearchResponse;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 네이버 Book API에 대한 페이징 수집 로직을 담당하는 컴포넌트입니다.
 *
 * <p>한 개의 검색어(query)에 대해 여러 페이지를 순차적으로 호출하며,
 * 조회된 각 {@link NaverBookItem} 을 콜백(consumer)으로 전달합니다.
 *
 * <p>풀스캔용 {@link #collectByQuery(String, Consumer)} 와
 * 상위 N 페이지까지만 수집하는 {@link #collectTopPages(String, int, Consumer)} 를 제공합니다.
 *
 * @author 박성준
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NaverBookQueryCollector {

  private final NaverBookClient naverBookClient;
  private final NaverBookApiProperties naverBookApiProperties;

  /**
   * 단일 쿼리에 대해 네이버 Book API를 페이징 호출하여
   * 가능한 범위(응답 total, 설정 maxStart)까지 전체를 수집합니다.
   *
   * <p>각 페이지에서 조회된 {@link NaverBookItem} 들은
   * 전달받은 {@code itemConsumer} 에 순차적으로 전달됩니다.
   *
   * @param query        네이버 API에 전달할 검색어
   * @param itemConsumer 각 도서 아이템을 처리할 콜백
   */
  public void collectByQuery(String query, Consumer<NaverBookItem> itemConsumer) {
    var searchProps = naverBookApiProperties.getSearch();
    int display = searchProps.getDisplay();
    int maxStart = searchProps.getMaxStart();
    String sort = searchProps.getSort();
    long intervalMs = searchProps.getRequestIntervalMs();

    int start = 1;

    while (true) {
      NaverBookSearchResponse response =
          naverBookClient.searchBooks(query, display, start, sort);

      if (response == null || response.items() == null || response.items().isEmpty()) {
        // 더 이상 가져올 데이터가 없으면 종료
        break;
      }

      response.items().forEach(itemConsumer);

      start += display;

      if (start > response.total() || start > maxStart) {
        // 응답 total 또는 설정 maxStart를 초과하면 종료
        break;
      }

      if (intervalMs > 0) {
        try {
          Thread.sleep(intervalMs);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
          log.warn("Collecting interrupted for query='{}'.", query);
          break;
        }
      }
    }
  }

  /**
   * 단일 쿼리에 대해 네이버 Book API를 페이징 호출하되,
   * 최신 순 상위 {@code maxPages} 페이지만 수집합니다.
   *
   * <p>예를 들어, display=100, maxPages=2 라면
   * 한 쿼리당 최대 200건(2페이지)까지만 조회합니다.
   * 각 페이지에서 조회된 {@link NaverBookItem} 들은
   * 전달받은 {@code itemConsumer} 에 순차적으로 전달됩니다.
   *
   * <p>기존 설정의 maxStart, total 값도 함께 고려하여,
   * 응답이 더 이상 없거나 설정 범위를 초과하는 경우에도 수집을 종료합니다.
   *
   * @param query        네이버 API에 전달할 검색어
   * @param maxPages     수집할 최대 페이지 수 (1 이상)
   * @param itemConsumer 각 도서 아이템을 처리할 콜백
   */
  public void collectTopPages(String query, int maxPages, Consumer<NaverBookItem> itemConsumer) {
    if (maxPages <= 0) {
      log.warn(
          "maxPages must be positive. query='{}', maxPages={}. Skip collecting.",
          query,
          maxPages
      );
      return;
    }

    var searchProps = naverBookApiProperties.getSearch();
    int display = searchProps.getDisplay();
    int maxStart = searchProps.getMaxStart();
    String sort = searchProps.getSort();
    long intervalMs = searchProps.getRequestIntervalMs();

    int start = 1;
    int pageCount = 0;

    while (true) {
      if (pageCount >= maxPages) {
        // 설정한 페이지 수만큼 수집을 완료하면 종료
        break;
      }

      NaverBookSearchResponse response =
          naverBookClient.searchBooks(query, display, start, sort);

      if (response == null || response.items() == null || response.items().isEmpty()) {
        // 더 이상 가져올 데이터가 없으면 종료
        break;
      }

      response.items().forEach(itemConsumer);
      pageCount++;

      start += display;

      if (start > response.total() || start > maxStart) {
        // 응답 total 또는 설정 maxStart를 초과하면 종료
        break;
      }

      if (intervalMs > 0) {
        try {
          Thread.sleep(intervalMs);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
          log.warn("Collecting interrupted for query='{}'.", query);
          break;
        }
      }
    }
  }
}
