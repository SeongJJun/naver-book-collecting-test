package com.todayreading.naverbook.util;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

/**
 * 네이버 도서 수집에서 사용할 검색 패턴을
 * 요일별로 분배해주는 스케줄 유틸리티입니다.
 *
 * <p>전체 패턴 리스트는 {@link QueryPatternGenerator#generateAllPatterns()} 에서 가져오며,
 * 각 패턴의 인덱스를 7로 나눈 나머지(index % 7)를 기준으로
 * 월요일부터 일요일까지 균등하게 분배합니다.
 *
 * <ul>
 *   <li>MONDAY    → index % 7 == 0</li>
 *   <li>TUESDAY   → index % 7 == 1</li>
 *   <li>WEDNESDAY → index % 7 == 2</li>
 *   <li>THURSDAY  → index % 7 == 3</li>
 *   <li>FRIDAY    → index % 7 == 4</li>
 *   <li>SATURDAY  → index % 7 == 5</li>
 *   <li>SUNDAY    → index % 7 == 6</li>
 * </ul>
 *
 * <p>이렇게 하면 일주일 동안 전체 패턴이 한 번씩은 모두 커버되며,
 * 패턴 개수가 늘어나거나 줄어들어도 자동으로 요일별 분배가 조정됩니다.
 *
 * @author 박성준
 * @since 1.0.0
 */
public class NaverBookQuerySchedule {

  private NaverBookQuerySchedule() {
    // 유틸리티 클래스이므로 인스턴스화 방지
  }

  /**
   * 주어진 요일에 대해 실행해야 할 검색 패턴 목록을 반환합니다.
   *
   * <p>전체 패턴 리스트의 인덱스를 7로 나눈 나머지와
   * 요일 인덱스를 비교하여 일치하는 패턴만 선택합니다.
   *
   * @param dayOfWeek 요일 (MONDAY ~ SUNDAY)
   * @return 해당 요일에 수행할 검색 패턴 목록
   */
  public static List<String> getPatternsFor(DayOfWeek dayOfWeek) {
    List<String> allPatterns = QueryPatternGenerator.generateAllPatterns();
    List<String> result = new ArrayList<>();

    int dayIndex = mapDayOfWeekToIndex(dayOfWeek);

    for (int i = 0; i < allPatterns.size(); i++) {
      if (i % 7 == dayIndex) {
        result.add(allPatterns.get(i));
      }
    }

    return result;
  }

  /**
   * 요일을 0~6 인덱스로 매핑합니다.
   *
   * <p>월요일을 0으로 시작하여 일요일까지 6으로 매핑합니다.
   *
   * @param dayOfWeek 요일
   * @return 0(MONDAY)~6(SUNDAY) 사이의 인덱스 값
   */
  private static int mapDayOfWeekToIndex(DayOfWeek dayOfWeek) {
    return switch (dayOfWeek) {
      case MONDAY -> 0;
      case TUESDAY -> 1;
      case WEDNESDAY -> 2;
      case THURSDAY -> 3;
      case FRIDAY -> 4;
      case SATURDAY -> 5;
      case SUNDAY -> 6;
    };
  }
}
