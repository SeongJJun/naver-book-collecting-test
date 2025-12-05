package com.todayreading.naverbook.collect;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

import com.todayreading.naverbook.client.NaverBookClient;
import com.todayreading.naverbook.config.NaverBookApiProperties;
import com.todayreading.naverbook.dto.NaverBookItem;
import com.todayreading.naverbook.dto.NaverBookSearchResponse;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * {@link NaverBookQueryCollector} 에 대한 단위 테스트입니다.
 *
 * <p>실제 네이버 API를 호출하지 않고,
 * {@link NaverBookClient} 와 {@link NaverBookApiProperties} 를 Mock 으로 대체하여
 * 페이징 로직과 itemHandler 호출이 기대대로 동작하는지 검증합니다.
 *
 * <p>핵심 검증 포인트:
 * <ul>
 *   <li>display, total, maxStart 를 기반으로 start 값이 적절히 증가하는지</li>
 *   <li>각 페이지에서 조회된 {@link NaverBookItem} 이 모두 handler 에 전달되는지</li>
 *   <li>조회 결과가 비었을 때 적절히 루프를 종료하는지</li>
 * </ul>
 *
 * @author 박성준
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class NaverBookQueryCollectorTest {

  @Mock
  private NaverBookClient naverBookClient; // 실제 네이버 API 대신 사용할 Mock Client

  @Mock
  private NaverBookApiProperties naverBookApiProperties; // 검색 설정 전체를 가진 Properties Mock

  @Mock
  private NaverBookApiProperties.SearchProperties searchProperties; // 그 중 search 부분 Mock

  @InjectMocks
  private NaverBookQueryCollector naverBookQueryCollector; // 위 Mock 들을 주입받을 대상 클래스

  private NaverBookItem item1;
  private NaverBookItem item2;
  private NaverBookItem item3;

  @BeforeEach
  void init() {
    // 테스트에서 사용할 가짜 도서 아이템 3개 생성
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

    item3 = new NaverBookItem(
        "title3",
        "link3",
        "image3",
        "author3",
        "20000",
        "18000",
        "publisher3",
        "20250103",
        "isbn-3",
        "description3"
    );
  }

  @Test
  void collectByQuery_should_call_handler_for_all_paged_items_and_stop_by_total() {
    // given
    String query = "0";

    // 검색 설정 값 Mock:
    // - display = 2 : 한 번에 2개씩 가져옴
    // - maxStart = 100 : start 가 이 값을 넘으면 더 이상 조회하지 않음
    // - sort = "date"
    // - requestIntervalMs = 0 : 테스트에서는 sleep 하지 않도록 0으로 설정
    when(naverBookApiProperties.getSearch()).thenReturn(searchProperties);
    when(searchProperties.getDisplay()).thenReturn(2);
    when(searchProperties.getMaxStart()).thenReturn(100);
    when(searchProperties.getSort()).thenReturn("date");
    when(searchProperties.getRequestIntervalMs()).thenReturn(0L);

    // 페이징 응답 시나리오 정의:
    // 1) start = 1 일 때:
    //    - total = 3 (전체 3건)
    //    - display = 2
    //    - items = [item1, item2]
    //
    // 2) start = 3 일 때:
    //    - total = 3
    //    - display = 2
    //    - items = [item3]
    //
    // 이후 start 는 5가 되지만, start(5) > total(3) 이므로
    // NaverBookQueryCollector 내부 로직에서 루프 종료가 되어야 한다.
    NaverBookSearchResponse page1 = new NaverBookSearchResponse(
        3,                  // total
        1,                  // start
        2,                  // display
        List.of(item1, item2) // items
    );

    NaverBookSearchResponse page2 = new NaverBookSearchResponse(
        3,                  // total
        3,                  // start
        2,                  // display
        List.of(item3)      // items
    );

    // NaverBookClient.searchBooks 가 start=1,3 일 때 위 응답을 반환하도록 Mock
    when(naverBookClient.searchBooks(eq(query), eq(2), eq(1), eq("date")))
        .thenReturn(page1);
    when(naverBookClient.searchBooks(eq(query), eq(2), eq(3), eq("date")))
        .thenReturn(page2);

    // 실제 핸들러 대신, 호출 횟수만 세는 카운터를 사용
    AtomicInteger handledCount = new AtomicInteger();
    Consumer<NaverBookItem> handler = item -> handledCount.incrementAndGet();

    // when
    // collectByQuery 를 호출하면, 내부에서 두 페이지를 순회하면서
    // item1, item2, item3 을 모두 handler 로 전달해야 한다.
    naverBookQueryCollector.collectByQuery(query, handler);

    // then
    // 1) handler 가 총 3번 (item1, item2, item3) 호출되었는지 확인
    org.junit.jupiter.api.Assertions.assertEquals(3, handledCount.get());

    // 2) searchBooks 가 start=1,3 에 대해 한 번씩, 총 2번 호출되었는지 확인
    verify(naverBookClient, times(1)).searchBooks(eq(query), eq(2), eq(1), eq("date"));
    verify(naverBookClient, times(1)).searchBooks(eq(query), eq(2), eq(3), eq("date"));

    // 3) 전체적으로도 searchBooks 가 2번만 호출되었는지 검증
    verify(naverBookClient, times(2))
        .searchBooks(eq(query), eq(2), anyInt(), eq("date"));
  }

  @Test
  void collectByQuery_should_stop_when_no_items_in_first_response() {
    // given
    String query = "1";

    // 검색 설정 값 Mock (위 테스트와 동일한 의미)
    when(naverBookApiProperties.getSearch()).thenReturn(searchProperties);
    when(searchProperties.getDisplay()).thenReturn(2);
    when(searchProperties.getMaxStart()).thenReturn(100);
    when(searchProperties.getSort()).thenReturn("date");
    when(searchProperties.getRequestIntervalMs()).thenReturn(0L);

    // 첫 페이지부터 items 가 비어있는 응답을 반환하도록 구성
    // - total = 0
    // - start = 1
    // - display = 2
    // - items = []
    NaverBookSearchResponse emptyPage = new NaverBookSearchResponse(
        0,              // total
        1,              // start
        2,              // display
        List.of()       // items (empty)
    );

    when(naverBookClient.searchBooks(eq(query), eq(2), eq(1), eq("date")))
        .thenReturn(emptyPage);

    // handler 가 몇 번 호출되는지 세기 위한 카운터
    AtomicInteger handledCount = new AtomicInteger();
    Consumer<NaverBookItem> handler = item -> handledCount.incrementAndGet();

    // when
    // 첫 응답부터 items 가 비어 있으므로, 내부 while 루프는 한 번만 돌고 종료되어야 한다.
    naverBookQueryCollector.collectByQuery(query, handler);

    // then
    // 1) handler 는 한 번도 호출되지 않아야 한다.
    org.junit.jupiter.api.Assertions.assertEquals(0, handledCount.get());

    // 2) searchBooks 는 start=1 에 대해서만 1번 호출되어야 한다.
    verify(naverBookClient, times(1))
        .searchBooks(eq(query), eq(2), eq(1), eq("date"));
  }
}
