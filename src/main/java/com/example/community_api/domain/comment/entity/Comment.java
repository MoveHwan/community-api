package com.example.community_api.domain.comment.entity;

import com.example.community_api.domain.post.entity.Post;
import com.example.community_api.domain.user.entity.User;
import com.example.community_api.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(
        name = "comments",
        indexes = {
                @Index(
                        name = "idx_comments_post_id_created_at",
                        columnList = "post_id, created_at, id"
                ),
                @Index(
                        name = "idx_comments_user_id",
                        columnList = "user_id"
                )
        }
)

@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Comment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User author;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    private Comment(String content, User author, Post post) {
        this.content = content;
        this.author = author;
        this.post = post;
    }

    public static Comment create(String content, User author, Post post) {
        return new Comment(content, author, post);
    }

    public void updateContent(String content) {
        this.content = content;
    }
}
