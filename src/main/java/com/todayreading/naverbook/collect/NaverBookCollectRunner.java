package com.todayreading.naverbook.collect;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 애플리케이션 시작 시 네이버 도서 수집을 한 번 실행하는 러너입니다.
 *
 * <p>현재는 Kafka 로 전송하지 않는 드라이런(dry-run) 모드를 사용하여,
 * 전체 패턴을 한 번 도는 데 걸리는 시간과 수집된 아이템 수를 로그로 확인하는 용도로 사용합니다.
 *
 * <p><b>주의</b>:
 * <ul>
 *   <li>애플리케이션을 기동할 때마다 수집 로직이 자동 실행됩니다.</li>
 *   <li>실제 운영 단계에서는 스케줄러(@Scheduled)나 별도의 배치/관리용 API로
 *       대체하거나, 이 러너를 비활성화하는 것이 좋습니다.</li>
 * </ul>
 *
 * @author 박성준
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NaverBookCollectRunner implements CommandLineRunner {

  private final NaverBookCollectService naverBookCollectService;

  /**
   * 스프링 부트가 애플리케이션 기동 직후 한 번 호출하는 메서드입니다.
   *
   * <p>현재는 네이버 도서 수집 드라이런을 전체 패턴 기준으로 한 번 수행한 뒤 종료합니다.
   *
   * @param args 애플리케이션 인자
   */
  @Override
  public void run(String... args) {
    log.info("Starting Naver book collecting dry-run...");

    // ✅ Kafka 전송 없이 시간/건수만 측정
//    naverBookCollectService.collectAllDryRun();

    // 만약 설정에 따라 특정 쿼리만 테스트하고 싶다면 이런 식으로도 가능:
    // naverBookCollectService.collectByQueryDryRun("a");  // 필요 시 별도 메서드로 분리 가능

    int maxPagesPerPattern = 2; // 테스트용: 패턴당 상위 2페이지
    naverBookCollectService.collectTopPagesDryRunForToday(maxPagesPerPattern);


    log.info("Naver book collecting dry-run finished.");
  }
}
