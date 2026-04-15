package com.escaperoom.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "review_tags",
    uniqueConstraints = @UniqueConstraint(columnNames = {"review_id", "tagged_user_id"})
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReviewTag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_id", nullable = false)
    private Review review;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tagged_user_id", nullable = false)
    private User taggedUser;

    @Builder
    public ReviewTag(Review review, User taggedUser) {
        if (review == null) {
            throw new IllegalArgumentException("Review must not be null");
        }
        if (taggedUser == null) {
            throw new IllegalArgumentException("Tagged user must not be null");
        }
        this.review = review;
        this.taggedUser = taggedUser;
    }
}
