package com.moodarchive.backend.dto;

import com.moodarchive.backend.entity.Post;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PostListResponse {
    private Long postNo;
    private String imageUrl;

    public static PostListResponse from(Post post, String imageUrl) {
        return PostListResponse.builder()
                .postNo(post.getNo())
                .imageUrl(imageUrl)
                .build();
    }
}
