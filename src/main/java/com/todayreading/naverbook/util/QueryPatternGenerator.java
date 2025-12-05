package com.todayreading.naverbook.util;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * 네이버 도서 수집 시 사용할 검색어 패턴을 생성하는 유틸리티 클래스입니다.
 * <p>
 * 숫자(0~9), 알파벳(a~z), 한글 초성(가~하) 등을 기반으로
 * 네이버 Book API에 전달할 쿼리 문자열 목록을 만들어냅니다.
 *
 * <p>이 클래스는 인스턴스화할 수 없으며, 모든 메서드는 정적 메서드로 제공합니다.
 *
 * @author 박성준
 * @since 1.0.0
 */
public final class QueryPatternGenerator {

  private QueryPatternGenerator() {
    // 유틸리티 클래스이므로 인스턴스 생성 방지
  }

  /**
   * 숫자(0~9), 알파벳(a~z), 한글 초성(가~하)을 모두 포함하는
   * 쿼리 패턴 리스트를 생성합니다.
   *
   * <p>반환되는 리스트는 불변 리스트가 아니므로,
   * 필요하다면 호출 측에서 별도의 불변 컬렉션으로 감쌀 수 있습니다.
   *
   * @return 숫자, 알파벳, 한글 초성 패턴을 모두 포함하는 문자열 리스트
   */
  public static List<String> generateAllPatterns() {
    List<String> result = new ArrayList<>();
    result.addAll(generateAsciiPatterns());
    result.addAll(generateHangulChoseongPatterns());
    return List.copyOf(result);
  }

  /**
   * 숫자(0~9)와 소문자 알파벳(a~z)에 해당하는
   * 단일 문자 쿼리 패턴 리스트를 생성합니다.
   *
   * <p>예: {@code ["0", "1", ..., "9", "a", ..., "z"]}
   *
   * @return 숫자 및 소문자 알파벳 패턴 리스트
   */
  private static List<String> generateAsciiPatterns() {
    List<String> queries = new ArrayList<>();

    // 0 ~ 9
    IntStream.rangeClosed('0', '9')
        .mapToObj(c -> String.valueOf((char) c))
        .forEach(queries::add);

    // a ~ z
    IntStream.rangeClosed('a', 'z')
        .mapToObj(c -> String.valueOf((char) c))
        .forEach(queries::add);

    return queries;
  }

  /**
   * 한글 초성(가~하)을 대표하는 음절을 기반으로
   * 단일 문자 쿼리 패턴 리스트를 생성합니다.
   *
   * <p>유니코드 한글 완성형(AC00)과 초성/중성/종성 규칙을 이용하여
   * 각 초성의 첫 번째 음절을 계산합니다.
   *
   * @return 한글 초성(가, 나, 다, ..., 하)에 해당하는 문자열 리스트
   */
  private static List<String> generateHangulChoseongPatterns() {
    List<String> queries = new ArrayList<>();

    final int HANGUL_BASE = 0xAC00; // '가'
    final int CHOSEONG_COUNT = 19; // 초성 갯수
    final int VOWEL_COUNT = 21; // 중성 갯수
    final int JONGSEONG_COUNT = 28; // 종성 갯수
    final int BLOCK_SIZE = VOWEL_COUNT * JONGSEONG_COUNT; // 588

    for (int i = 0; i < CHOSEONG_COUNT; i++) {
      char syllable = (char) (HANGUL_BASE + (i * BLOCK_SIZE));
      queries.add(String.valueOf(syllable));
    }

    return queries;
  }
}
