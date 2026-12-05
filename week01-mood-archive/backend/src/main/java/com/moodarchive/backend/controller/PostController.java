package com.moodarchive.backend.controller;

import com.moodarchive.backend.dto.PostCreateRequest;
import com.moodarchive.backend.dto.PostDetailResponse;
import com.moodarchive.backend.dto.PostListResponse;
import com.moodarchive.backend.dto.PostUpdateRequest;
import com.moodarchive.backend.dto.common.ApiResponseDto;
import com.moodarchive.backend.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponseDto<PostDetailResponse>> createPost(
            @Valid @RequestPart("post") PostCreateRequest postCreateRequest,
            @RequestPart("file") MultipartFile file
            ){
        Long userId = 1L;
        log.info("포스트 작성, 작성자: userId={}", userId);

        PostDetailResponse postDetailResponse =
                postService.createPost(postCreateRequest, userId, file);

        log.info("포스트 작성 완료: postNo={}",
                postDetailResponse.getPostNo());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.success(postDetailResponse, "포스트가 작성되었습니다."));
    }

    @PutMapping(
            value = "/{postNo}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ApiResponseDto<PostDetailResponse>> updatePost(
            @PathVariable Long postNo,
            @Valid @RequestPart("post")PostUpdateRequest postUpdateRequest,
            @RequestPart(value = "file", required = false) MultipartFile file
            ){
        // 1. 수정 요청 로그
        log.info("=== 포스트 수정 요청 : {} ===", postNo);

        // 2. PostService.updatePost() 호출
        PostDetailResponse postDetailResponse = postService.updatePost(postNo, postUpdateRequest, file);

        // 3. 수정 완료 로그
        log.info("포스트 수정 완료: postNo={}",
                postDetailResponse.getPostNo());

        // 공통 응답 반환
        return ResponseEntity.ok(
                ApiResponseDto.success(postDetailResponse, "포스트가 수정되었습니다.")
        );
    }

    @DeleteMapping("/{postNo}")
    public ResponseEntity<ApiResponseDto<Void>> deletePost(
            @PathVariable Long postNo
    ){
        log.info("=== 포스트 삭제 요청 : {} ===", postNo);

        postService.deletePost(postNo);

        log.info("포스트 삭제 완료");

        return ResponseEntity.ok(ApiResponseDto.success(null,"포스트가 삭제되었습니다."));
    }
}
