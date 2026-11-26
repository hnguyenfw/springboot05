package nguyen.spri.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Landing, user home, and admin home page controller.
 */
@Controller
public class HomeController {

    @GetMapping({"/", "/home"})
    public String home(
            @RequestParam(value = "forbidden", required = false) String forbidden,
            ModelMap model) {
        if ("true".equalsIgnoreCase(forbidden)) {
            model.addAttribute("error", "Bạn không có quyền truy cập trang quản trị.");
        }
        return "web/home";
    }

    @GetMapping({"/admin", "/admin/home"})
    public String adminHome() {
        return "admin/home";
    }
}
