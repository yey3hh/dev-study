package com.moodarchive.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
@Setter
public class PostUpdateRequest {

    @NotBlank(message = "제목을 입력해주세요")
    @Size(max = 50, message = "제목은 50자 이하여야 합니다.")
    private String title;

    @NotBlank(message = "내용을 입력해주세요.")
    private String content;

    @Size(max = 2048, message = "출처 URL은 2048자 이하여야 합니다.")
    private String sourceUrl;
}
