package com.escaperoom.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.escaperoom.domain.Store.BookingType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Store 엔티티")
class StoreTest {

    @Test
    @DisplayName("정상 입력으로 Store 생성에 성공한다")
    void createStore_success() {
        Store store = Store.builder()
            .name("홍대 방탈출")
            .region("서울")
            .district("홍대")
            .address("서울시 마포구 홍익로 1")
            .bookingUrl("https://booking.example.com")
            .bookingType(BookingType.NAVER)
            .build();

        assertThat(store.getName()).isEqualTo("홍대 방탈출");
        assertThat(store.getRegion()).isEqualTo("서울");
        assertThat(store.getDistrict()).isEqualTo("홍대");
        assertThat(store.getBookingType()).isEqualTo(BookingType.NAVER);
    }

    @Test
    @DisplayName("name이 blank이면 예외가 발생한다")
    void createStore_blankName_throwsException() {
        assertThatThrownBy(() -> Store.builder()
            .name("  ")
            .region("서울")
            .district("홍대")
            .bookingUrl("https://booking.example.com")
            .build()
        ).isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("name");
    }

    @Test
    @DisplayName("bookingUrl이 null이면 예외가 발생한다")
    void createStore_nullBookingUrl_throwsException() {
        assertThatThrownBy(() -> Store.builder()
            .name("홍대 방탈출")
            .region("서울")
            .district("홍대")
            .bookingUrl(null)
            .build()
        ).isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Booking URL");
    }

    @Test
    @DisplayName("bookingType이 null이면 NAVER로 기본값이 설정된다")
    void createStore_nullBookingType_defaultsToNaver() {
        Store store = Store.builder()
            .name("홍대 방탈출")
            .region("서울")
            .district("홍대")
            .bookingUrl("https://booking.example.com")
            .bookingType(null)
            .build();

        assertThat(store.getBookingType()).isEqualTo(BookingType.NAVER);
    }
}
