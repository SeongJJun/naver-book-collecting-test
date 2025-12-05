package com.todayreading.naverbook.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 네이버 책 검색 API의 item 한 건을 표현하는 DTO.
 * 불변 record 타입으로 정의.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record NaverBookItem(

    String title,
    String link,
    String image,
    String author,
    String price,
    String discount,
    String publisher,
    String pubdate,
    String isbn,
    String description
) {
}
