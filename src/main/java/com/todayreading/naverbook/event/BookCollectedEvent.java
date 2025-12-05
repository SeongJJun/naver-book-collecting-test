package com.todayreading.naverbook.event;


import com.todayreading.naverbook.dto.NaverBookItem;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 네이버 도서 API에서 수집한 한 건의 도서 정보를
 * Kafka 를 통해 정제 서버로 전달할 때 사용하는 이벤트 객체입니다.
 *
 * <p>source / collectedAt 같은 공통 메타 정보와
 * 실제 네이버 응답 데이터(payload)를 함께 담습니다.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class BookCollectedEvent {

  /**
   * 데이터 출처를 나타내는 식별자입니다.
   * 예: "NAVER", "ALADIN", "NANET" 등
   */
  private String source;

  /**
   * 이 이벤트가 생성(수집)된 시각입니다.
   * 수집 시점 기준으로 기록합니다.
   */
  private LocalDateTime collectedAt;

  /**
   * 네이버 도서 API에서 조회한 원본 도서 정보입니다.
   * NaverBookItem 의 모든 필드를 그대로 포함합니다.
   */
  private NaverBookItem payload;

  
}
