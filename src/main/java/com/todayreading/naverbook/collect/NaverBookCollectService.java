package com.todayreading.naverbook.collect;

import com.todayreading.naverbook.dto.NaverBookItem;
import com.todayreading.naverbook.event.BookCollectedEvent;
import com.todayreading.naverbook.event.NaverBookKafkaProducer;
import com.todayreading.naverbook.util.NaverBookQuerySchedule;
import com.todayreading.naverbook.util.QueryPatternGenerator;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 네이버 책 데이터를 수집(collecting)하고,
 * 수집한 도서 정보를 {@link BookCollectedEvent} 로 감싸 Kafka 로 전송하는 서비스입니다.
 *
 * <p>실제 네이버 Book API 페이징 호출 로직은
 * {@link NaverBookQueryCollector} 에 위임하며,
 * 이 클래스는 쿼리 패턴 오케스트레이션과 이벤트 생성/전송에만 집중합니다.
 *
 * @author 박성준
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NaverBookCollectService {

  private final NaverBookQueryCollector naverBookQueryCollector;
  private final NaverBookKafkaProducer naverBookKafkaProducer;

  /**
   * 설정된 모든 쿼리 패턴에 대해 네이버 Book API를 호출하여 데이터를 수집합니다.
   *
   * <p>쿼리 패턴은 {@link QueryPatternGenerator}에서 생성합니다.
   * 각 패턴에 대해 {@link #collectByQuery(String)}를 호출합니다.
   *
   * <p>이 메서드는 Kafka 로 이벤트를 실제 전송하는 "풀스캔" 플로우에 해당합니다.
   */
  public void collectAll() {
    var queries = QueryPatternGenerator.generateAllPatterns();

    for (String query : queries) {
      collectByQuery(query);
    }
  }

  /**
   * 단일 쿼리에 대해 {@link NaverBookQueryCollector}를 사용하여
   * 네이버 Book API를 페이징 호출하고,
   * 조회된 각 {@link NaverBookItem} 을 {@link BookCollectedEvent} 로 감싸
   * Kafka 로 전송합니다.
   *
   * @param query 네이버 API에 전달할 검색어
   */
  public void collectByQuery(String query) {
    naverBookQueryCollector.collectByQuery(
        query,
        item -> {
          BookCollectedEvent event =
              BookCollectedEvent.builder()
                  .source("NAVER")
                  .collectedAt(LocalDateTime.now())
                  .payload(item)
                  .build();

          naverBookKafkaProducer.send(event);
        });
  }

  /**
   * 지정된 검색 패턴 목록에 대해,
   * 각 패턴마다 최신 순 상위 {@code maxPages} 페이지만 수집합니다.
   *
   * <p>예를 들어 display=100, maxPages=2 라면
   * 한 패턴당 최대 200건까지만 조회하게 되므로,
   * 정기 증분 수집 스케줄에서 가볍게 사용할 수 있습니다.
   *
   * @param patterns  수집할 검색 패턴 목록
   * @param maxPages  패턴당 수집할 최대 페이지 수 (1 이상)
   */
  public void collectTopPagesByPatterns(List<String> patterns, int maxPages) {
    if (patterns == null || patterns.isEmpty()) {
      log.info("No query patterns provided. Skip collectTopPagesByPatterns.");
      return;
    }
    if (maxPages <= 0) {
      log.warn("maxPages must be positive. maxPages={}. Skip collectTopPagesByPatterns.", maxPages);
      return;
    }

    log.info(
        "Start collectTopPagesByPatterns. patternCount={}, maxPages={}",
        patterns.size(),
        maxPages
    );

    for (String query : patterns) {
      naverBookQueryCollector.collectTopPages(
          query,
          maxPages,
          item -> {
            BookCollectedEvent event =
                BookCollectedEvent.builder()
                    .source("NAVER")
                    .collectedAt(LocalDateTime.now())
                    .payload(item)
                    .build();

            naverBookKafkaProducer.send(event);
          });
    }

    log.info(
        "Finished collectTopPagesByPatterns. patternCount={}, maxPages={}",
        patterns.size(),
        maxPages
    );
  }

  /**
   * 네이버 Book API 전체 수집을 드라이런(dry-run)으로 수행합니다.
   *
   * <p>Kafka 로 이벤트를 전송하지 않고,
   * {@link NaverBookQueryCollector}로부터 조회된 아이템 개수와
   * 전체 소요 시간을 로그로 남깁니다.
   *
   * <p>실제 운영 스케줄 주기를 결정하기 전에,
   * "전체 패턴을 한 번 도는 데 얼마나 시간이 걸리는지 / 몇 건 정도 수집되는지"
   * 감을 잡기 위한 용도로 사용합니다.
   */
  public void collectAllDryRun() {
    var queries = QueryPatternGenerator.generateAllPatterns();

    long startTimeMs = System.currentTimeMillis();
    AtomicLong totalItemCount = new AtomicLong(0L);

    log.info("Starting dry-run collectAll. queryCount={}", queries.size());

    for (String query : queries) {
      AtomicLong perQueryCount = new AtomicLong(0L);

      naverBookQueryCollector.collectByQuery(
          query,
          item -> {
            perQueryCount.incrementAndGet();
            totalItemCount.incrementAndGet();
          });

      long countForQuery = perQueryCount.get();
      log.info("Dry-run collected items for query='{}': {}", query, countForQuery);
    }

    long endTimeMs = System.currentTimeMillis();
    long elapsedMs = endTimeMs - startTimeMs;
    double elapsedSeconds = elapsedMs / 1000.0;

    log.info(
        "Dry-run collectAll completed. queries={}, totalItems={}, elapsedMs={} ({} s)",
        queries.size(),
        totalItemCount.get(),
        elapsedMs,
        elapsedSeconds
    );
  }

  /**
   * 오늘 요일 기준으로, 증분 수집(상위 N 페이지) 드라이런을 수행합니다.
   *
   * <p>Kafka 전송 없이 {@link NaverBookQueryCollector#collectTopPages(String, int, java.util.function.Consumer)} 를
   * 사용하여 아이템 개수와 소요 시간을 로그로만 남깁니다.
   *
   * @param maxPagesPerPattern 패턴당 수집할 최대 페이지 수
   */
  public void collectTopPagesDryRunForToday(int maxPagesPerPattern) {
    LocalDate today = LocalDate.now();
    DayOfWeek dayOfWeek = today.getDayOfWeek();

    var patterns = NaverBookQuerySchedule.getPatternsFor(dayOfWeek);

    if (patterns == null || patterns.isEmpty()) {
      log.info("Dry-run incremental: no patterns for dayOfWeek={}. Skip.", dayOfWeek);
      return;
    }
    if (maxPagesPerPattern <= 0) {
      log.warn("Dry-run incremental: maxPagesPerPattern must be positive. value={}", maxPagesPerPattern);
      return;
    }

    long startTimeMs = System.currentTimeMillis();
    AtomicLong totalItemCount = new AtomicLong(0L);

    log.info(
        "Dry-run incremental start. date={}, dayOfWeek={}, patternCount={}, maxPagesPerPattern={}",
        today,
        dayOfWeek,
        patterns.size(),
        maxPagesPerPattern
    );

    for (String query : patterns) {
      AtomicLong perQueryCount = new AtomicLong(0L);

      naverBookQueryCollector.collectTopPages(
          query,
          maxPagesPerPattern,
          item -> {
            perQueryCount.incrementAndGet();
            totalItemCount.incrementAndGet();
          });

      log.info(
          "Dry-run incremental collected items for query='{}': {}",
          query,
          perQueryCount.get()
      );
    }

    long endTimeMs = System.currentTimeMillis();
    long elapsedMs = endTimeMs - startTimeMs;
    double elapsedSeconds = elapsedMs / 1000.0;

    log.info(
        "Dry-run incremental completed. date={}, dayOfWeek={}, patternCount={}, totalItems={}, elapsedMs={} ({} s), maxPagesPerPattern={}",
        today,
        dayOfWeek,
        patterns.size(),
        totalItemCount.get(),
        elapsedMs,
        elapsedSeconds,
        maxPagesPerPattern
    );
  }
}
