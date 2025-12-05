package com.todayreading.naverbook.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 스프링 스케줄링 기능을 활성화하는 설정 클래스입니다.
 *
 * <p>이 설정이 활성화되어 있어야 {@code @Scheduled} 애노테이션이
 * 정상적으로 동작하여 주기적인 배치 작업을 수행할 수 있습니다.
 *
 * @author 박성준
 * @since 1.0.0
 */
@Configuration
@EnableScheduling
public class NaverBookSchedulingConfig {
  // 별도 빈 정의는 필요 없으며, 애노테이션만으로 스케줄링이 활성화됩니다.
}
