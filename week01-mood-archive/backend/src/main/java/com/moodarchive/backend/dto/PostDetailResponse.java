package com.moodarchive.backend.dto;

import com.moodarchive.backend.entity.Image;
import com.moodarchive.backend.entity.Post;
import com.moodarchive.backend.entity.User;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class PostDetailResponse {
    private Long postNo;
    private String title;
    private String content;
    private String nickname;
    private String imageUrl;
    private String sourceUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static PostDetailResponse from(Post post, String imageUrl) {
        return PostDetailResponse.builder()
                .postNo(post.getNo())
                .title(post.getTitle())
                .content(post.getContent())
                .nickname(post.getUser().getNickname())
                .imageUrl(imageUrl)
                .sourceUrl(post.getSourceUrl())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }
}
