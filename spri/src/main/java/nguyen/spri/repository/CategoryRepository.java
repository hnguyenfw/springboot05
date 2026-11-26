package nguyen.spri.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import nguyen.spri.entity.Category;

/**
 * Spring Data JPA repository for {@link Category}.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Page<Category> findAll(Pageable pageable);

    Page<Category> findByCategoryNameContainingIgnoreCase(String keyword, Pageable pageable);

    @Query("SELECT c FROM Category c WHERE LOWER(c.categoryName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Category> findByNameContaining(@Param("keyword") String keyword, Pageable page);
}
