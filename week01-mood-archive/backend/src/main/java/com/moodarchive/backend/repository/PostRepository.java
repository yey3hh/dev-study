package com.moodarchive.backend.repository;

import com.moodarchive.backend.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    /**
     *  전체 조회하기 - isDeleted가 false인 게시글만 조회
     *  논리 삭제 방식
     *  @Query("SELECT p FROM Post p WHERE p.isDeleted = false")
     *  List<Post> findByIsDeletedFalse();
     *  단순한 조건이라 아래로 변경
     */
    Page<Post> findByIsDeletedFalse(Pageable pageable);

    Optional<Post> findByNoAndIsDeletedFalse(Long postNo);
}
