package org.example.bookretail.repository;

import org.example.bookretail.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByTitleContainingIgnoreCase(String title);
    List<Book> findByAuthorContainingIgnoreCase(String author);
    List<Book> findByCategoryIgnoreCase(String category);

    @Query("SELECT b FROM Book b WHERE (:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%',:title,'%'))) " +
            "AND (:author IS NULL OR LOWER(b.author) LIKE LOWER(CONCAT('%',:author,'%'))) " +
            "AND (:category IS NULL OR LOWER(b.category) = LOWER(:category)) " +
            "AND (:minPrice IS NULL OR b.price >= :minPrice) " +
            "AND (:maxPrice IS NULL OR b.price <= :maxPrice)")
    List<Book> search(@Param("title") String title,
                      @Param("author") String author,
                      @Param("category") String category,
                      @Param("minPrice") Double minPrice,
                      @Param("maxPrice") Double maxPrice);
}





