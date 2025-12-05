package com.todayreading.naverbook.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * 네이버 도서 검색 Open API의 전체 응답을 표현하는 DTO 입니다.
 *
 * <p>검색 결과 메타데이터(빌드 시각, 전체 개수, 시작 위치, 노출 개수)와
 * 실제 도서 목록(items)을 함께 담습니다.</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true) // 응답 JSON에 이 레코드에 없는 필드가 있어도 무시하고 파싱
public record NaverBookSearchResponse(
    int total,                       // 전체 검색 결과 수
    int start,                       // 현재 페이지의 시작 위치
    int display,                     // 현재 페이지에서 보여주는 아이템 수
    List<NaverBookItem> items        // 도서 개별 정보 리스트
) {
}
