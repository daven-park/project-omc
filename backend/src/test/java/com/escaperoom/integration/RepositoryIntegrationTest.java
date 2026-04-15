package com.escaperoom.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.escaperoom.domain.Store;
import com.escaperoom.domain.Store.BookingType;
import com.escaperoom.domain.Theme;
import com.escaperoom.domain.User;
import com.escaperoom.domain.User.Provider;
import com.escaperoom.repository.StoreRepository;
import com.escaperoom.repository.ThemeRepository;
import com.escaperoom.repository.UserRepository;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ActiveProfiles("test")
@DisplayName("Repository 통합 테스트 (Testcontainers)")
class RepositoryIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("escaperoom_test")
        .withUsername("test")
        .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.enabled", () -> "true");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    @Autowired
    private TestEntityManager em;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private ThemeRepository themeRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Flyway 마이그레이션 후 Store 저장 및 조회에 성공한다")
    void saveAndFindStore() {
        Store store = Store.builder()
            .name("홍대 방탈출")
            .region("서울")
            .district("홍대")
            .bookingUrl("https://booking.example.com")
            .bookingType(BookingType.NAVER)
            .build();

        storeRepository.save(store);
        em.flush();
        em.clear();

        List<Store> results = storeRepository.findByRegionAndDistrict("서울", "홍대");
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("홍대 방탈출");
    }

    @Test
    @DisplayName("테마를 지역으로 조회할 수 있다")
    void findThemesByRegion() {
        Store store = storeRepository.save(Store.builder()
            .name("홍대 방탈출")
            .region("서울")
            .district("홍대")
            .bookingUrl("https://booking.example.com")
            .bookingType(BookingType.NAVER)
            .build());

        themeRepository.save(Theme.builder()
            .store(store)
            .name("공포의 방")
            .genre("공포")
            .difficulty(3)
            .minPlayers(2)
            .maxPlayers(6)
            .durationMin(60)
            .build());

        em.flush();
        em.clear();

        List<Theme> themes = themeRepository.findByRegion("서울");
        assertThat(themes).hasSize(1);
        assertThat(themes.get(0).getName()).isEqualTo("공포의 방");
    }

    @Test
    @DisplayName("User 이메일 중복 체크가 동작한다")
    void userEmailDuplicateCheck() {
        userRepository.save(User.builder()
            .email("test@example.com")
            .nickname("testuser")
            .provider(Provider.LOCAL)
            .build());
        em.flush();

        assertThat(userRepository.existsByEmail("test@example.com")).isTrue();
        assertThat(userRepository.existsByEmail("other@example.com")).isFalse();
    }

    @Test
    @DisplayName("닉네임으로 User를 검색할 수 있다")
    void searchUserByNickname() {
        userRepository.save(User.builder()
            .email("alice@example.com")
            .nickname("alice_escape")
            .provider(Provider.LOCAL)
            .build());
        userRepository.save(User.builder()
            .email("bob@example.com")
            .nickname("bob_room")
            .provider(Provider.LOCAL)
            .build());
        em.flush();
        em.clear();

        List<User> results = userRepository.findByNicknameContainingIgnoreCase("escape");
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getNickname()).isEqualTo("alice_escape");
    }
}
