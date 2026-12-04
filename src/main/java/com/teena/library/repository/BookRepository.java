package com.teena.library.repository;

import com.teena.library.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {
    boolean existsByIsbn(String isbn);

    @Query("""
        select b from Book b
        where (:q is null or lower(b.title) like lower(concat('%', :q, '%'))
                          or lower(b.author) like lower(concat('%', :q, '%')))
          and (:genre is null or lower(b.genre) = lower(:genre))
        """)
    Page<Book> search(@Param("q") String q, @Param("genre") String genre, Pageable pageable);

    @Query("select coalesce(sum(b.totalCopies), 0) from Book b")
    long sumTotalCopies();

    @Query("select coalesce(sum(b.availableCopies), 0) from Book b")
    long sumAvailableCopies();
}
