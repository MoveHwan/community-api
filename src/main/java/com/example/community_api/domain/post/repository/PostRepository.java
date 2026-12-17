package com.example.community_api.domain.post.repository;

import com.example.community_api.domain.post.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {

    @Query(
            value = """
        SELECT p
        FROM Post p
        JOIN FETCH p.author
        ORDER BY p.createdAt DESC, p.id DESC
    """,
            countQuery = """
        SELECT COUNT(p)
        FROM Post p
    """
    )
    Page<Post> findAllWithAuthor(Pageable pageable);

    @Query("""
        SELECT p
        FROM Post p
        JOIN FETCH p.author
        WHERE p.id = :postId
    """)
    Optional<Post> findByIdWithAuthor(@Param("postId") Long postId);
}
