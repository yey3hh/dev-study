package com.moodarchive.backend.service;

import com.moodarchive.backend.dto.PostCreateRequest;
import com.moodarchive.backend.dto.PostDetailResponse;
import com.moodarchive.backend.dto.PostListResponse;
import com.moodarchive.backend.dto.PostUpdateRequest;
import com.moodarchive.backend.entity.Image;
import com.moodarchive.backend.entity.Post;
import com.moodarchive.backend.entity.User;
import com.moodarchive.backend.repository.ImageRepository;
import com.moodarchive.backend.repository.PostRepository;
import com.moodarchive.backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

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
    private final ImageService imageService;
    private final UserRepository userRepository;

    public Page<PostListResponse> getPostList(Pageable pageable) {
        log.debug("포스트 목록 조회");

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
        log.debug("포스트 상세 조회: postNo={}", postNo);

        // 1. 게시글 조회 및 예외 처리
        Post post = postRepository
                .findByNoAndIsDeletedFalse(postNo)
                .orElseThrow(() ->
                        new EntityNotFoundException("존재하지 않는 게시글입니다.")
                );

        // 2. 이미지 경로 조회
        String imageUrl = imageRepository.findByPostNo(postNo).map(Image::getPath).orElse(null);

        // 3. DTO 변환 및 반환
        return PostDetailResponse.from(post, imageUrl);
    }

    @Transactional
    public PostDetailResponse createPost(PostCreateRequest postCreateRequest, Long userId, MultipartFile file) {
        log.debug("포스트 작성 시작: userId={}", userId);

        // 1. 작성자 조회
        User user = userRepository
                .findById(userId)
                .orElseThrow(() ->
                        new EntityNotFoundException("존재하지 않는 회원입니다.")
                );

        // 2. Post.builder()로 객체 생성
        Post post = Post.builder()
                .title(postCreateRequest.getTitle())
                .content(postCreateRequest.getContent())
                .sourceUrl(postCreateRequest.getSourceUrl())
                .user(user)
                .build();

        Post savedPost = postRepository.save(post);

        Image savedImage = imageService.saveImage(file, savedPost);

        return PostDetailResponse.from(savedPost, savedImage.getPath());
    }

    @Transactional
    public PostDetailResponse updatePost(
            Long postNo,
            PostUpdateRequest postUpdateRequest,
            MultipartFile file
    ){
        log.debug("포스트 수정 시작: postNo={}", postNo);
        Post post = postRepository
                .findByNoAndIsDeletedFalse(postNo)
                .orElseThrow(() ->
                        new EntityNotFoundException("존재하지 않는 게시글입니다.")
                );

        post.update(
                postUpdateRequest.getTitle(),
                postUpdateRequest.getContent(),
                postUpdateRequest.getSourceUrl()
        );

        Image image = imageRepository.findByPostNo(postNo)
                .orElse(null);

        if (file != null && !file.isEmpty()) {
            // 기존 이미지 유무에 따라 처리
            if (image != null) {
                image = imageService.replaceImage(file, image);
            } else {
                image = imageService.saveImage(file, post);
            }
        }

        String imageUrl = image != null ? image.getPath() : null;

        return PostDetailResponse.from(post, imageUrl);
    }

    @Transactional
    public void deletePost(Long postNo) {
        log.debug("포스트 삭제 시작: postNo={}", postNo);

        Post post = postRepository
                .findByNoAndIsDeletedFalse(postNo)
                .orElseThrow(() ->
                        new EntityNotFoundException("존재하지 않는 게시글입니다.")
                );

        post.delete();
    }

}
