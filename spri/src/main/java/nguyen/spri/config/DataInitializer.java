package nguyen.spri.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import nguyen.spri.entity.User;
import nguyen.spri.repository.UserRepository;
import nguyen.spri.service.UserService;

/**
 * Seeds a default administrator account if none exists yet so admin features can be verified immediately.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserService userService;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password("admin123")
                    .email("admin@spri.local")
                    .fullName("Quản trị viên")
                    .phone("0900000000")
                    .role("ADMIN")
                    .active(true)
                    .build();
            userService.createByAdmin(admin);
        }
    }
}
