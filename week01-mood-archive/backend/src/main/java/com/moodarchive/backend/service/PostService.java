package com.moodarchive.backend.service;

import com.moodarchive.backend.dto.PostDetailResponse;
import com.moodarchive.backend.dto.PostListResponse;
import com.moodarchive.backend.entity.Image;
import com.moodarchive.backend.entity.Post;
import com.moodarchive.backend.repository.ImageRepository;
import com.moodarchive.backend.repository.PostRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class PostService {
    private final PostRepository postRepository;
    private final ImageRepository imageRepository;

    public Page<PostListResponse> getPostList(Pageable pageable) {
        log.info("=== 이미지 포스트 전체 조회 ===");

        // 1. 게시글 목록 조회
        Page<Post> posts = postRepository.findByIsDeletedFalse(pageable);

        // 2. 게시글 번호 추출
        List<Long> postNos = posts.getContent().stream().map(Post::getNo).toList();

        // 3. 이미지 목록 조회
        List<Image> images = imageRepository.findByPostNoIn(postNos);

        // 4. 게시글과 이미지 매칭
        Map<Long, Image> imageMap = images.stream().collect(Collectors.toMap(
                image -> image.getPost().getNo(),
                image -> image
        ));

        // 5. dto 변환 및 반환
        return posts.map(post -> {
            Image image = imageMap.get(post.getNo());
            String imageUrl = image != null ? image.getPath() : null;

            return PostListResponse.from(post, imageUrl);
        });
    }

    public PostDetailResponse getPostDetail(Long postNo) {
        log.info("=== 이미지 포스트 상세 조회 : postNo = {} ===", postNo);

        // 1. 게시글 조회 및 예외 처리
        Post post = postRepository.findByNoAndIsDeletedFalse(postNo).orElseThrow(() -> new EntityNotFoundException("존재하지 않는 게시글입니다."));

        // 2. 이미지 경로 조회
        String imageUrl = imageRepository.findByPostNo(postNo).map(Image::getPath).orElse(null);

        // 3. DTO 변환 및 반환
        return PostDetailResponse.from(post, imageUrl);
    }
}
