package com.todayreading.naverbook.collect;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.todayreading.naverbook.dto.NaverBookItem;
import com.todayreading.naverbook.event.BookCollectedEvent;
import com.todayreading.naverbook.event.NaverBookKafkaProducer;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * {@link NaverBookCollectService} 에 대한 단위 테스트입니다.
 *
 * <p>실제 네이버 API나 Kafka 를 사용하지 않고,
 * {@link NaverBookQueryCollector} 와 {@link NaverBookKafkaProducer} 를 Mock 으로 대체하여
 * collectByQuery 로직이 올바르게 위임되는지만 검증합니다.
 *
 * <p>핵심 검증 포인트:
 * <ul>
 *   <li>queryCollector 에서 전달한 {@link NaverBookItem} 들이</li>
 *   <li>{@link BookCollectedEvent} 로 감싸져 kafkaProducer.send(...) 로 전달되는지</li>
 * </ul>
 *
 * @author 박성준
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class) // JUnit5 + Mockito 연동을 위한 확장 기능 활성화
class NaverBookCollectServiceTest {

  @Mock
  private NaverBookQueryCollector naverBookQueryCollector; // 쿼리별 수집 로직 Mock

  @Mock
  private NaverBookKafkaProducer naverBookKafkaProducer;   // Kafka 전송 로직 Mock

  @InjectMocks
  private NaverBookCollectService naverBookCollectService; // 위 두 Mock을 주입받는 대상 클래스

  private NaverBookItem item1;
  private NaverBookItem item2;

  @BeforeEach
  void init() {
    // 테스트에서 사용할 가짜 NaverBookItem 2개 생성
    item1 = new NaverBookItem(
        "title1",
        "link1",
        "image1",
        "author1",
        "10000",
        "9000",
        "publisher1",
        "20250101",
        "isbn-1",
        "description1"
    );

    item2 = new NaverBookItem(
        "title2",
        "link2",
        "image2",
        "author2",
        "15000",
        "12000",
        "publisher2",
        "20250102",
        "isbn-2",
        "description2"
    );
  }

  @Test
  void collectByQuery_should_send_event_for_each_item() {
    // given
    String query = "0";

    // queryCollector.collectByQuery(query, itemHandler)를 호출했을 때
    // 내부에서 itemHandler.accept(...)가 두 번 호출되는 상황을 시뮬레이션한다.
    doAnswer(invocation -> {
      // collectByQuery 가 전달받은 파라미터 추출
      String passedQuery = invocation.getArgument(0, String.class);
      @SuppressWarnings("unchecked")
      Consumer<NaverBookItem> itemHandler = invocation.getArgument(1, Consumer.class);

      // NaverBookCollectService.collectByQuery 에서 넘긴 query 가 그대로 전달되었는지 확인
      Assertions.assertEquals(query, passedQuery);

      // 실제 수집 로직에서 page 에서 가져온 item 들을 handler 에 넘기는 것처럼,
      // init() 에서 생성해둔 item1, item2 를 흘려보낸다.
      itemHandler.accept(item1);
      itemHandler.accept(item2);

      return null; // void 메서드를 mock 할 때 doAnswer 의 관례적인 반환값
    }).when(naverBookQueryCollector).collectByQuery(eq(query), any());

    // when
    // 테스트 대상 메서드 호출: 내부적으로 queryCollector.collectByQuery(...) 를 호출해야 한다.
    naverBookCollectService.collectByQuery(query);

    // then
    // 위에서 item 2개를 handler 로 넘겼으므로,
    // kafkaProducer.send(...) 는 정확히 2번 호출되어야 한다.
    verify(naverBookKafkaProducer, times(2)).send(any(BookCollectedEvent.class));
  }
}
