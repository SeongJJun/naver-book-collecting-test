package com.todayreading.naverbook.collect;

import com.todayreading.naverbook.util.NaverBookQuerySchedule;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 네이버 도서 증분(부분) 수집을 매일 수행하는 스케줄러입니다.
 *
 * <p>{@link NaverBookQuerySchedule} 을 통해 오늘 요일에 대응하는
 * 검색 패턴 목록을 조회하고, 각 패턴에 대해
 * {@link NaverBookCollectService#collectTopPagesByPatterns(List, int)} 를 호출하여
 * 상위 몇 페이지만 수집합니다.
 *
 * @author 박성준
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DailyNaverBookScheduler {

  private final NaverBookCollectService naverBookCollectService;

  /**
   * 매일 새벽 3시에 증분 수집을 실행합니다.
   *
   * <p>오늘 날짜의 {@link DayOfWeek} 를 기준으로
   * {@link NaverBookQuerySchedule#getPatternsFor(DayOfWeek)} 를 호출해
   * 오늘 처리할 검색 패턴 목록을 가져온 뒤,
   * 각 패턴에 대해 최신 순 상위 {@code maxPagesPerPattern} 페이지만 수집합니다.
   */
//  @Scheduled(cron = "0 0 3 * * *", zone = "Asia/Seoul")

  // 매일 3시 → 테스트용 1분마다
  @Scheduled(cron = "0 */1 * * * *", zone = "Asia/Seoul")
  public void runDailyIncrementalCollect() {
    LocalDate today = LocalDate.now();
    DayOfWeek dayOfWeek = today.getDayOfWeek();

    List<String> patterns = NaverBookQuerySchedule.getPatternsFor(dayOfWeek);
    if (patterns == null || patterns.isEmpty()) {
      log.info(
          "No patterns assigned for dayOfWeek={}. Skip daily incremental collect.",
          dayOfWeek
      );
      return;
    }

    int maxPagesPerPattern = 2; // 패턴당 상위 2페이지까지 수집 (필요 시 설정으로 분리 가능)

    log.info(
        "Start daily incremental collect. date={}, dayOfWeek={}, patternCount={}, maxPagesPerPattern={}",
        today,
        dayOfWeek,
        patterns.size(),
        maxPagesPerPattern
    );

    naverBookCollectService.collectTopPagesByPatterns(patterns, maxPagesPerPattern);

    log.info(
        "Finished daily incremental collect. date={}, dayOfWeek={}, patternCount={}",
        today,
        dayOfWeek,
        patterns.size()
    );
  }
}
