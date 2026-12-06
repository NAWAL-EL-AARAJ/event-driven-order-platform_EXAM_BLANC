package nawal.enset.ma.inventory.query.repository;

import nawal.enset.ma.inventory.query.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, String> { }
