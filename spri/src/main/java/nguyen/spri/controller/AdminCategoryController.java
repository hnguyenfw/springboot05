package nguyen.spri.controller;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.RequiredArgsConstructor;
import nguyen.spri.entity.Category;
import nguyen.spri.service.CategoryService;
import nguyen.spri.service.IStorageService;

/**
 * Admin CRUD, search, and pagination controller for {@link Category}.
 */
@Controller
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;
    private final IStorageService storageService;

    @GetMapping({"", "/"})
    public String list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            ModelMap model) {
        int safePage = Math.max(page, 0);
        int safeSize = (size > 0 && size <= 50) ? size : 5;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("id").descending());
        Page<Category> categoryPage = categoryService.search(keyword, pageable);

        model.addAttribute("categoryPage", categoryPage);
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        model.addAttribute("currentPage", categoryPage.getNumber());
        model.addAttribute("totalPages", categoryPage.getTotalPages());
        model.addAttribute("size", safeSize);
        model.addAttribute("searchPaginated", false);
        return "admin/category/list";
    }

    @RequestMapping("/searchpaginated")
    public String search(
            ModelMap model,
            @RequestParam(name = "name", required = false) String name,
            @RequestParam("page") Optional<Integer> page,
            @RequestParam("size") Optional<Integer> size) {
        int count = (int) categoryService.count();
        int currentPage = Math.max(page.orElse(1), 1);
        int pageSize = Math.max(size.orElse(3), 1);

        Pageable pageable = PageRequest.of(currentPage - 1, pageSize, Sort.by("categoryName"));
        Page<Category> resultPage;

        if (StringUtils.hasText(name)) {
            String trimmedName = name.trim();
            resultPage = categoryService.findByNameContaining(trimmedName, pageable);
            model.addAttribute("name", trimmedName);
            model.addAttribute("keyword", trimmedName);
        } else {
            resultPage = categoryService.findAll(pageable);
            model.addAttribute("name", "");
            model.addAttribute("keyword", "");
        }

        int totalPages = resultPage.getTotalPages();
        if (totalPages > 0) {
            int start = Math.max(1, currentPage - 2);
            int end = Math.min(currentPage + 2, totalPages);
            if (totalPages > count && count > 0) {
                if (end == totalPages) {
                    start = Math.max(1, end - count);
                } else if (start == 1) {
                    end = Math.min(totalPages, start + count);
                }
            }
            List<Integer> pageNumbers = IntStream.rangeClosed(start, end)
                    .boxed()
                    .collect(Collectors.toList());
            model.addAttribute("pageNumbers", pageNumbers);
        }

        model.addAttribute("categoryPage", resultPage);
        model.addAttribute("currentPage", resultPage.getNumber());
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("size", pageSize);
        model.addAttribute("searchPaginated", true);
        return "admin/category/list";
    }

    @GetMapping("/add")
    public String showAddForm(ModelMap model) {
        model.addAttribute("category", new Category());
        model.addAttribute("isEdit", false);
        return "admin/category/form";
    }

    @PostMapping("/add")
    public String handleAdd(
            @ModelAttribute("category") Category category,
            @RequestParam(value = "iconFile", required = false) MultipartFile iconFile,
            ModelMap model,
            RedirectAttributes redirectAttributes) {
        try {
            if (iconFile != null && !iconFile.isEmpty()) {
                category.setIcons(storageService.store(iconFile));
            }
            categoryService.save(category);
            redirectAttributes.addFlashAttribute("success", "Thêm danh mục thành công.");
            return "redirect:/admin/categories";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("isEdit", false);
            return "admin/category/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable("id") Long id,
            ModelMap model,
            RedirectAttributes redirectAttributes) {
        Category existing = categoryService.findById(id).orElse(null);
        if (existing == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy danh mục với ID: " + id);
            return "redirect:/admin/categories";
        }
        model.addAttribute("category", existing);
        model.addAttribute("isEdit", true);
        return "admin/category/form";
    }

    @PostMapping("/edit/{id}")
    public String handleEdit(
            @PathVariable("id") Long id,
            @ModelAttribute("category") Category formCategory,
            @RequestParam(value = "iconFile", required = false) MultipartFile iconFile,
            ModelMap model,
            RedirectAttributes redirectAttributes) {
        Category existing = categoryService.findById(id).orElse(null);
        if (existing == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy danh mục với ID: " + id);
            return "redirect:/admin/categories";
        }
        try {
            existing.setCategoryName(formCategory.getCategoryName());
            existing.setStatus(formCategory.isStatus());
            if (iconFile != null && !iconFile.isEmpty()) {
                String stored = storageService.store(iconFile);
                existing.setIcons(stored);
            } else if (StringUtils.hasText(formCategory.getIcons())) {
                existing.setIcons(formCategory.getIcons().trim());
            }
            categoryService.save(existing);
            redirectAttributes.addFlashAttribute("success", "Cập nhật danh mục thành công.");
            return "redirect:/admin/categories";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            formCategory.setId(id);
            if (!StringUtils.hasText(formCategory.getIcons())) {
                formCategory.setIcons(existing.getIcons());
            }
            model.addAttribute("category", formCategory);
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("isEdit", true);
            return "admin/category/form";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteGet(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        return performDelete(id, redirectAttributes);
    }

    @PostMapping("/delete/{id}")
    public String deletePost(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        return performDelete(id, redirectAttributes);
    }

    private String performDelete(Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Xóa danh mục thành công.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }
}
