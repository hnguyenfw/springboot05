package nguyen.spri;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import nguyen.spri.entity.Category;
import nguyen.spri.entity.User;
import nguyen.spri.repository.CategoryRepository;
import nguyen.spri.repository.UserRepository;
import nguyen.spri.service.UserService;

@SpringBootTest
@Transactional
class AppIntegrationTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserService userService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void registerLoginAndLogoutFlowWorks() throws Exception {
        // 1. Register new USER
        mockMvc.perform(post("/register")
                        .characterEncoding("UTF-8")
                        .param("username", "nguyenvana")
                        .param("email", "vana@example.com")
                        .param("fullName", "Nguyễn Văn A")
                        .param("phone", "0912345678")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("success"));

        User saved = userRepository.findByUsername("nguyenvana").orElseThrow();
        assertThat(saved.getRole()).isEqualTo("USER");
        assertThat(saved.getPassword()).isNotEqualTo("secret123");
        assertThat(saved.getFullName()).isEqualTo("Nguyễn Văn A");

        // 2. Duplicate username & duplicate email rejected
        mockMvc.perform(post("/register")
                        .param("username", "nguyenvana")
                        .param("email", "other@example.com")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeExists("error"));

        mockMvc.perform(post("/register")
                        .param("username", "anotheruser")
                        .param("email", "vana@example.com")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"))
                .andExpect(model().attributeExists("error"));

        // 3. Wrong password login fails
        mockMvc.perform(post("/login")
                        .param("username", "nguyenvana")
                        .param("password", "wrongpass"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(model().attributeExists("error"));

        // 4. Valid USER login goes to /home and sets session
        MvcResult userLogin = mockMvc.perform(post("/login")
                        .param("username", "nguyenvana")
                        .param("password", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home"))
                .andReturn();

        MockHttpSession userSession = (MockHttpSession) userLogin.getRequest().getSession(false);
        assertThat(userSession).isNotNull();
        assertThat(userSession.getAttribute("user")).isInstanceOf(User.class);

        // 5. Logout invalidates session
        mockMvc.perform(get("/logout").session(userSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));
        assertThat(userSession.isInvalid()).isTrue();

        // 6. Valid ADMIN login goes to /admin/categories
        mockMvc.perform(post("/login")
                        .param("username", "admin")
                        .param("password", "admin123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categories"));
    }

    @Test
    void adminInterceptorBlocksGuestAndRegularUser() throws Exception {
        // Guest blocked -> /login
        mockMvc.perform(get("/admin/categories"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        // Regular USER blocked -> /home?forbidden=true
        User regularUser = userService.register(User.builder()
                .username("normaluser")
                .email("normal@example.com")
                .password("pass123")
                .fullName("Người dùng thường")
                .build());
        MockHttpSession userSession = new MockHttpSession();
        userSession.setAttribute("user", regularUser);

        mockMvc.perform(get("/admin/categories").session(userSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home?forbidden=true"));

        mockMvc.perform(get("/admin/users").session(userSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/home?forbidden=true"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void adminCategoryCrudSearchAndPaginationWork() throws Exception {
        MockHttpSession adminSession = loginAsSeededAdmin();

        MockMultipartFile iconFile = new MockMultipartFile(
                "iconFile",
                "phone.png",
                "image/png",
                "fake-png-content".getBytes(StandardCharsets.UTF_8));

        // Create with UTF-8 Vietnamese name and icon upload
        mockMvc.perform(multipart("/admin/categories/add")
                        .file(iconFile)
                        .session(adminSession)
                        .characterEncoding("UTF-8")
                        .param("categoryName", "Điện thoại thông minh")
                        .param("status", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categories"));

        Category created = categoryRepository.findAll().stream()
                .filter(c -> "Điện thoại thông minh".equals(c.getCategoryName()))
                .findFirst()
                .orElseThrow();
        assertThat(created.getIcons()).isNotBlank();
        String originalIcon = created.getIcons();

        // Add more matching categories to verify pagination with keyword
        for (int i = 1; i <= 6; i++) {
            categoryRepository.save(Category.builder()
                    .categoryName("Điện máy mẫu " + i)
                    .status(true)
                    .build());
        }

        // Page 0 and Page 1 with keyword "Điện"
        MvcResult page0Result = mockMvc.perform(get("/admin/categories")
                        .session(adminSession)
                        .param("keyword", "Điện")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/category/list"))
                .andExpect(model().attribute("keyword", "Điện"))
                .andExpect(model().attribute("currentPage", 0))
                .andExpect(model().attribute("totalPages", 2))
                .andReturn();

        Page<Category> page0 = (Page<Category>) page0Result.getModelAndView().getModel().get("categoryPage");
        assertThat(page0.getContent()).hasSize(5);

        mockMvc.perform(get("/admin/categories")
                        .session(adminSession)
                        .param("keyword", "Điện")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("currentPage", 1))
                .andExpect(model().attribute("totalPages", 2));

        // Search with no results -> totalPages == 0 cleanly
        mockMvc.perform(get("/admin/categories")
                        .session(adminSession)
                        .param("keyword", "KhongTonTaiXYZ"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("totalPages", 0));

        // Test /admin/categories/searchpaginated with 1-based page and size=3
        mockMvc.perform(get("/admin/categories/searchpaginated")
                        .session(adminSession)
                        .param("name", "Điện")
                        .param("page", "2")
                        .param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/category/list"))
                .andExpect(model().attribute("name", "Điện"))
                .andExpect(model().attributeExists("pageNumbers"))
                .andExpect(model().attribute("totalPages", 3));

        // Edit without uploading new file preserves existing icon
        mockMvc.perform(multipart("/admin/categories/edit/" + created.getId())
                        .session(adminSession)
                        .characterEncoding("UTF-8")
                        .param("categoryName", "Điện thoại cao cấp")
                        .param("_status", "on"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categories"));

        Category updated = categoryRepository.findById(created.getId()).orElseThrow();
        assertThat(updated.getCategoryName()).isEqualTo("Điện thoại cao cấp");
        assertThat(updated.isStatus()).isFalse();
        assertThat(updated.getIcons()).isEqualTo(originalIcon);

        // Delete category
        mockMvc.perform(get("/admin/categories/delete/" + created.getId()).session(adminSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categories"));
        assertThat(categoryRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void adminUserCrudPreservesPasswordAndBlocksSelfDelete() throws Exception {
        MockHttpSession adminSession = loginAsSeededAdmin();
        User admin = (User) adminSession.getAttribute("user");

        // Admin creates a user
        mockMvc.perform(post("/admin/users/add")
                        .session(adminSession)
                        .characterEncoding("UTF-8")
                        .param("username", "staff01")
                        .param("email", "staff01@example.com")
                        .param("password", "initialPass")
                        .param("fullName", "Trần Thị Bình")
                        .param("phone", "0988777666")
                        .param("role", "USER")
                        .param("_active", "on")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        User staff = userRepository.findByUsername("staff01").orElseThrow();
        String originalHash = staff.getPassword();

        // Update leaving password blank -> preserves old password hash
        mockMvc.perform(post("/admin/users/edit/" + staff.getId())
                        .session(adminSession)
                        .characterEncoding("UTF-8")
                        .param("username", "staff01")
                        .param("email", "staff01@example.com")
                        .param("password", "")
                        .param("fullName", "Trần Thị Bình (Sửa)")
                        .param("phone", "0988777666")
                        .param("role", "ADMIN")
                        .param("_active", "on")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));

        User editedStaff = userRepository.findById(staff.getId()).orElseThrow();
        assertThat(editedStaff.getPassword()).isEqualTo(originalHash);
        assertThat(editedStaff.getRole()).isEqualTo("ADMIN");
        assertThat(userService.authenticate("staff01", "initialPass").getId()).isEqualTo(staff.getId());

        // Search by Vietnamese fullName
        mockMvc.perform(get("/admin/users")
                        .session(adminSession)
                        .param("keyword", "Trần Thị Bình"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user/list"))
                .andExpect(model().attribute("totalPages", 1));

        // Block self-deletion
        mockMvc.perform(get("/admin/users/delete/" + admin.getId()).session(adminSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("error"));
        assertThat(userRepository.findById(admin.getId())).isPresent();

        // Deleting another user succeeds
        mockMvc.perform(get("/admin/users/delete/" + staff.getId()).session(adminSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"))
                .andExpect(flash().attributeExists("success"));
        assertThat(userRepository.findById(staff.getId())).isEmpty();
    }

    private MockHttpSession loginAsSeededAdmin() throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                        .param("username", "admin")
                        .param("password", "admin123"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }
}
