package com.todayreading.naverbook.event;

import com.todayreading.naverbook.dto.NaverBookItem;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * 네이버 도서 수집 결과(BookCollectedEvent)를
 * Kafka 토픽으로 전송하는 Producer 클래스입니다.
 *
 * <p>NaverBookCollectService 에서 네이버 API 응답을
 * BookCollectedEvent 로 감싼 뒤, 이 Producer 를 통해
 * Kafka 로 전달합니다.
 *
 * <p>현재는 단일 토픽(TOPIC_NAME)에만 전송하며,
 * 추후 필요 시 토픽 분리나 라우팅 로직을 확장할 수 있습니다.
 *
 * @author 박성준
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NaverBookKafkaProducer {

  /**
   * 네이버 도서 원본 데이터를 전송할 Kafka 토픽 이름입니다.
   *
   * <p>처음에는 하드코딩으로 두고, 이후 설정 파일(application.yaml)로
   * 분리하는 방향으로 개선할 수 있습니다.
   */
  private static final String TOPIC_NAME = "naver-book.raw";

  private final KafkaTemplate<String, BookCollectedEvent> kafkaTemplate;

  /**
   * BookCollectedEvent 를 Kafka 토픽으로 비동기 전송합니다.
   *
   * @param event 네이버 도서 수집 이벤트
   */
  public void send(BookCollectedEvent event) {
    if (event == null) {
      log.warn("빈 이벤트(BookCollectedEvent)를 전송하려고 했습니다. 전송을 건너뜁니다.");
      return;
    }

    // 파티션 키로 사용할 값 (예: ISBN)
    String key = null;

    NaverBookItem payload = event.getPayload();
    if (payload != null && payload.isbn() != null) {
      key = payload.isbn();
    }

    try {
      kafkaTemplate.send(TOPIC_NAME, key, event);
      if (log.isDebugEnabled()) {
        log.debug(
            "Kafka 토픽으로 BookCollectedEvent 전송 완료. topic={}, key={}, source={}, collectedAt={}",
            TOPIC_NAME,
            key,
            event.getSource(),
            event.getCollectedAt());
      }
    } catch (Exception e) {
      // send() 는 비동기지만, 직렬화 실패 등은 여기서 예외가 터질 수 있어 로그를 남겨둡니다.
      log.error(
          "Kafka 토픽으로 BookCollectedEvent 전송 실패. topic={}, key={}",
          TOPIC_NAME,
          key,
          e);
    }
  }
}
