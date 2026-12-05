package com.example.todo.todo;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TodoRepository extends JpaRepository<Todo, Long> {
    List<Todo> findByUser_IdOrderByIdAsc(Long userId);

    Optional<Todo> findByIdAndUser_Id(Long id, Long userId);

    @Modifying
    @Query(value = "DELETE FROM todos WHERE user_id = :userId", nativeQuery = true)
    void deleteByOwner(@Param("userId") Long userId);

    @Query(value = "SELECT t.* FROM todos t WHERE t.user_id = :userId "
            + "AND instr(t.title, :keyword) > 0 ORDER BY t.id ASC", nativeQuery = true)
    List<Todo> searchByOwnerAndTitle(@Param("userId") Long userId, @Param("keyword") String keyword);
}
