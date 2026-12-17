package com.example.community_api.domain.comment.repository;

import com.example.community_api.domain.comment.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query(
            value = """
            SELECT c
            FROM Comment c
            JOIN FETCH c.author
            WHERE c.post.id = :postId
            ORDER BY c.createdAt DESC, c.id DESC
        """,
            countQuery = """
            SELECT COUNT(c)
            FROM Comment c
            WHERE c.post.id = :postId
        """
    )
    Page<Comment> findAllByPostIdWithAuthor(
            @Param("postId") Long postId,
            Pageable pageable
    );

    @Query("""
        SELECT c
        FROM Comment c
        JOIN FETCH c.author
        WHERE c.id = :commentId
    """)
    Optional<Comment> findByIdWithAuthor(
            @Param("commentId") Long commentId
    );
}