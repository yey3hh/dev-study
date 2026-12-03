package com.moodarchive.backend.repository;

import com.moodarchive.backend.entity.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImageRepository extends JpaRepository<Image, Long> {
    /**
     * 이미지 상세 조회용
     * @param postNo
     * @return
     */
    Optional<Image> findByPostNo(Long postNo);

    /**
     * 목록 조회용 (N+1 문제 방지)
     * @param postNos
     * @return
     */
    List<Image> findByPostNoIn(List<Long> postNos);
}
