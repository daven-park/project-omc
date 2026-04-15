package com.escaperoom.repository;

import com.escaperoom.domain.User;
import com.escaperoom.domain.User.Provider;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByProviderAndProviderId(Provider provider, String providerId);

    boolean existsByEmail(String email);

    boolean existsByNickname(String nickname);

    List<User> findByNicknameContainingIgnoreCase(String nickname);
}
