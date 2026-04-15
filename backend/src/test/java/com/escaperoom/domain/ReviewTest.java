package com.escaperoom.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Review 엔티티")
class ReviewTest {

    private final Theme mockTheme = mock(Theme.class);
    private final User mockUser = mock(User.class);

    @Test
    @DisplayName("정상 입력으로 Review 생성에 성공한다")
    void createReview_success() {
        Review review = Review.builder()
            .theme(mockTheme)
            .user(mockUser)
            .rating(4)
            .content("정말 무서웠어요!")
            .spoiler(false)
            .build();

        assertThat(review.getRating()).isEqualTo(4);
        assertThat(review.getContent()).isEqualTo("정말 무서웠어요!");
        assertThat(review.isSpoiler()).isFalse();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 6, -1})
    @DisplayName("rating이 1~5 범위를 벗어나면 예외가 발생한다")
    void createReview_invalidRating_throwsException(int rating) {
        assertThatThrownBy(() -> Review.builder()
            .theme(mockTheme)
            .user(mockUser)
            .rating(rating)
            .build()
        ).isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Rating");
    }

    @Test
    @DisplayName("theme이 null이면 예외가 발생한다")
    void createReview_nullTheme_throwsException() {
        assertThatThrownBy(() -> Review.builder()
            .theme(null)
            .user(mockUser)
            .rating(3)
            .build()
        ).isInstanceOf(IllegalArgumentException.class);
    }
}
