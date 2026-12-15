package com.moodarchive.backend.repository;

import com.moodarchive.backend.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    // 논리 삭제되지 않은 게시글 목록 조회
    Page<Post> findByIsDeletedFalse(Pageable pageable);

    // 논리 삭제되지 않은 게시글 상세 조회
    Optional<Post> findByNoAndIsDeletedFalse(Long postNo);
}
