package nguyen.spri.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * JPA entity representing a product category.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "category")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cate_id")
    private Long id;

    @Column(name = "cate_name", nullable = false, length = 255)
    private String categoryName;

    @Column(name = "icons", length = 255)
    private String icons;

    @Builder.Default
    @Column(name = "status", nullable = false)
    private boolean status = true;

    @Transient
    public String getName() {
        return this.categoryName;
    }

    @Transient
    public String getImages() {
        return this.icons;
    }
}
