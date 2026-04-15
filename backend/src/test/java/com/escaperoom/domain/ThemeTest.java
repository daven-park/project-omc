package com.escaperoom.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Theme 엔티티")
class ThemeTest {

    private final Store mockStore = mock(Store.class);

    @Test
    @DisplayName("정상 입력으로 Theme 생성에 성공한다")
    void createTheme_success() {
        Theme theme = Theme.builder()
            .store(mockStore)
            .name("공포의 방")
            .genre("공포")
            .difficulty(3)
            .minPlayers(2)
            .maxPlayers(6)
            .durationMin(60)
            .build();

        assertThat(theme.getName()).isEqualTo("공포의 방");
        assertThat(theme.getDifficulty()).isEqualTo(3);
    }

    @Test
    @DisplayName("store가 null이면 예외가 발생한다")
    void createTheme_nullStore_throwsException() {
        assertThatThrownBy(() -> Theme.builder()
            .store(null)
            .name("공포의 방")
            .build()
        ).isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Store");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 6, -1})
    @DisplayName("difficulty가 1~5 범위를 벗어나면 예외가 발생한다")
    void createTheme_invalidDifficulty_throwsException(int difficulty) {
        assertThatThrownBy(() -> Theme.builder()
            .store(mockStore)
            .name("공포의 방")
            .difficulty(difficulty)
            .build()
        ).isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Difficulty");
    }

    @Test
    @DisplayName("name이 blank이면 예외가 발생한다")
    void createTheme_blankName_throwsException() {
        assertThatThrownBy(() -> Theme.builder()
            .store(mockStore)
            .name("")
            .build()
        ).isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("name");
    }
}
