package nguyen.spri.service;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import nguyen.spri.entity.Category;

/**
 * Service contract for managing {@link Category} records.
 */
public interface CategoryService {

    Page<Category> findAll(Pageable pageable);

    Page<Category> search(String keyword, Pageable pageable);

    Page<Category> findByNameContaining(String keyword, Pageable page);

    long count();

    Optional<Category> findById(Long id);

    Category save(Category category);

    void deleteById(Long id);
}
