package com.moodarchive.backend.controller;

import com.moodarchive.backend.dto.PostDetailResponse;
import com.moodarchive.backend.dto.PostListResponse;
import com.moodarchive.backend.dto.common.ApiResponseDto;
import com.moodarchive.backend.service.PostService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@Slf4j
public class PostController {
    private final PostService postService;

    @GetMapping
    public ResponseEntity<ApiResponseDto<Page<PostListResponse>>> getPostList(
            @PageableDefault(
                    size = 12,
                    sort = {"createdAt", "no"},
                    direction = Sort.Direction.DESC
            )Pageable pageable){
        log.info("=== 이미지 리스트 조회 요청 ===");

        Page<PostListResponse> posts = postService.getPostList(pageable);
        return ResponseEntity.ok(ApiResponseDto.success(posts, "이미지 리스트 조회 성공"));
    }

    @GetMapping("/{postNo}")
    public ResponseEntity<ApiResponseDto<PostDetailResponse>> getPostDetail(
            @PathVariable Long postNo
    ) {
        PostDetailResponse post = postService.getPostDetail(postNo);

        return ResponseEntity.ok(ApiResponseDto.success(post, "포스트 상세 조회 성공"));
    }
}
