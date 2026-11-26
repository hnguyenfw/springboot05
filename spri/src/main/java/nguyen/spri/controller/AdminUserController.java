package nguyen.spri.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import nguyen.spri.entity.User;
import nguyen.spri.service.UserService;

/**
 * Admin CRUD, search, and pagination controller for {@link User}.
 */
@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @GetMapping({"", "/"})
    public String list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            ModelMap model) {
        int safePage = Math.max(page, 0);
        int safeSize = (size > 0 && size <= 50) ? size : 5;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("id").descending());
        Page<User> userPage = userService.search(keyword, pageable);

        model.addAttribute("userPage", userPage);
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        model.addAttribute("currentPage", userPage.getNumber());
        model.addAttribute("totalPages", userPage.getTotalPages());
        model.addAttribute("size", safeSize);
        return "admin/user/list";
    }

    @GetMapping("/add")
    public String showAddForm(ModelMap model) {
        model.addAttribute("userForm", new User());
        model.addAttribute("isEdit", false);
        return "admin/user/form";
    }

    @PostMapping("/add")
    public String handleAdd(
            @ModelAttribute("userForm") User userForm,
            ModelMap model,
            RedirectAttributes redirectAttributes) {
        try {
            userService.createByAdmin(userForm);
            redirectAttributes.addFlashAttribute("success", "Thêm người dùng thành công.");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("isEdit", false);
            return "admin/user/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable("id") Long id,
            ModelMap model,
            RedirectAttributes redirectAttributes) {
        User existing = userService.findById(id).orElse(null);
        if (existing == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy người dùng với ID: " + id);
            return "redirect:/admin/users";
        }
        User formCopy = User.builder()
                .id(existing.getId())
                .username(existing.getUsername())
                .password("")
                .email(existing.getEmail())
                .fullName(existing.getFullName())
                .phone(existing.getPhone())
                .avatar(existing.getAvatar())
                .role(existing.getRole())
                .active(existing.isActive())
                .build();
        model.addAttribute("userForm", formCopy);
        model.addAttribute("isEdit", true);
        return "admin/user/form";
    }

    @PostMapping("/edit/{id}")
    public String handleEdit(
            @PathVariable("id") Long id,
            @ModelAttribute("userForm") User userForm,
            ModelMap model,
            RedirectAttributes redirectAttributes) {
        try {
            userService.updateByAdmin(id, userForm);
            redirectAttributes.addFlashAttribute("success", "Cập nhật người dùng thành công.");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException ex) {
            userForm.setId(id);
            model.addAttribute("userForm", userForm);
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("isEdit", true);
            return "admin/user/form";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteGet(
            @PathVariable("id") Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        return performDelete(id, session, redirectAttributes);
    }

    @PostMapping("/delete/{id}")
    public String deletePost(
            @PathVariable("id") Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        return performDelete(id, session, redirectAttributes);
    }

    private String performDelete(Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Object sessionObj = session.getAttribute("user");
        if (sessionObj instanceof User currentUser && id.equals(currentUser.getId())) {
            redirectAttributes.addFlashAttribute("error", "Không thể tự xóa tài khoản đang đăng nhập!");
            return "redirect:/admin/users";
        }
        try {
            userService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Xóa người dùng thành công.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }
}
