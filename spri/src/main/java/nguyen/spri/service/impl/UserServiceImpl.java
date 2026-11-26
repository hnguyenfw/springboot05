package nguyen.spri.service.impl;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;
import nguyen.spri.entity.User;
import nguyen.spri.repository.UserRepository;
import nguyen.spri.service.UserService;

/**
 * Default {@link UserService} implementation using BCrypt password hashing.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User register(User user) {
        normalizeBasicFields(user);
        validateUsernameAndEmailPresent(user);
        if (!StringUtils.hasText(user.getPassword())) {
            throw new IllegalArgumentException("Mật khẩu không được để trống.");
        }
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email đã được sử dụng.");
        }

        user.setRole("USER");
        user.setActive(true);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public User authenticate(String username, String rawPassword) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(rawPassword)) {
            throw new IllegalArgumentException("Vui lòng nhập tên đăng nhập và mật khẩu.");
        }
        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không đúng."));

        String storedPassword = user.getPassword();
        boolean matches;
        if (storedPassword != null && storedPassword.startsWith("$2")) {
            matches = passwordEncoder.matches(rawPassword, storedPassword);
        } else {
            matches = rawPassword.equals(storedPassword);
            if (matches) {
                user.setPassword(passwordEncoder.encode(rawPassword));
                userRepository.save(user);
            }
        }
        if (!matches) {
            throw new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không đúng.");
        }
        if (!user.isActive()) {
            throw new IllegalArgumentException("Tài khoản đã bị vô hiệu hóa.");
        }
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> search(String keyword, Pageable pageable) {
        if (!StringUtils.hasText(keyword)) {
            return userRepository.findAll(pageable);
        }
        String trimmed = keyword.trim();
        return userRepository
                .findByUsernameContainingIgnoreCaseOrFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        trimmed, trimmed, trimmed, pageable);
    }

    @Override
    public User createByAdmin(User user) {
        normalizeBasicFields(user);
        validateUsernameAndEmailPresent(user);
        if (!StringUtils.hasText(user.getPassword())) {
            throw new IllegalArgumentException("Mật khẩu không được để trống khi tạo mới.");
        }
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email đã được sử dụng.");
        }
        user.setRole(normalizeRole(user.getRole()));
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public User updateByAdmin(Long id, User updated) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng với ID: " + id));

        normalizeBasicFields(updated);
        validateUsernameAndEmailPresent(updated);

        if (userRepository.existsByUsernameAndIdNot(updated.getUsername(), id)) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
        }
        if (userRepository.existsByEmailAndIdNot(updated.getEmail(), id)) {
            throw new IllegalArgumentException("Email đã được sử dụng.");
        }

        existing.setUsername(updated.getUsername());
        existing.setEmail(updated.getEmail());
        existing.setFullName(updated.getFullName());
        existing.setPhone(updated.getPhone());
        existing.setAvatar(updated.getAvatar());
        existing.setRole(normalizeRole(updated.getRole()));
        existing.setActive(updated.isActive());

        // Keep the existing encoded password if admin left the password input blank.
        if (StringUtils.hasText(updated.getPassword())) {
            existing.setPassword(passwordEncoder.encode(updated.getPassword()));
        }

        return userRepository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("Không tìm thấy người dùng để xóa.");
        }
        userRepository.deleteById(id);
    }

    private void normalizeBasicFields(User user) {
        if (user.getUsername() != null) {
            user.setUsername(user.getUsername().trim());
        }
        if (user.getEmail() != null) {
            user.setEmail(user.getEmail().trim());
        }
        if (user.getFullName() != null) {
            user.setFullName(user.getFullName().trim());
        }
        if (user.getPhone() != null) {
            user.setPhone(user.getPhone().trim());
        }
    }

    private void validateUsernameAndEmailPresent(User user) {
        if (!StringUtils.hasText(user.getUsername())) {
            throw new IllegalArgumentException("Tên đăng nhập không được để trống.");
        }
        if (!StringUtils.hasText(user.getEmail())) {
            throw new IllegalArgumentException("Email không được để trống.");
        }
    }

    private String normalizeRole(String role) {
        return "ADMIN".equalsIgnoreCase(role) ? "ADMIN" : "USER";
    }
}
