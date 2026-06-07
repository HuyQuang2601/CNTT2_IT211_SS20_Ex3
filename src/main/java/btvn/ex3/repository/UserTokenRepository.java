package btvn.ex3.repository;

import btvn.ex3.entity.AppUser;
import btvn.ex3.entity.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    Optional<UserToken> findByRefreshToken(String refreshToken);
    List<UserToken> findByUserAndIsRevokedFalse(AppUser user);
    void deleteByUser(AppUser user);
}
