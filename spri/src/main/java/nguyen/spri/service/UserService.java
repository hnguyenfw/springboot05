package nguyen.spri.service;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import nguyen.spri.entity.User;

/**
 * Service contract for user authentication and administration.
 */
public interface UserService {

    User register(User user);

    User authenticate(String username, String rawPassword);

    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    Page<User> findAll(Pageable pageable);

    Page<User> search(String keyword, Pageable pageable);

    User createByAdmin(User user);

    User updateByAdmin(Long id, User updated);

    void deleteById(Long id);
}
