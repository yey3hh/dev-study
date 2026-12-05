package com.moodarchive.backend.service;

import com.moodarchive.backend.entity.Image;
import com.moodarchive.backend.entity.Post;
import com.moodarchive.backend.repository.ImageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ImageService {
    private final ImageRepository imageRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public Image saveImage(MultipartFile file, Post post){
        // 1. 이미지 유효성 검증
        String extension = validateImage(file);
        String originalName = file.getOriginalFilename();

        // 2. 실제 이미지 파일 저장
        String storedName = storeFile(file, extension);

        // 3. Image Entity 생성 및 DB 저장
        Image image = Image.builder()
                .originalName(originalName)
                .storedName(storedName)
                .path("/uploads/" + storedName)
                .post(post)
                .build();

        return imageRepository.save(image);
    }

    // 반환 타입을 void가 아닌 String으로 지정한 이유 : 검증이 끝난 후 파일 확장자(extension)를 반환하기 위해
    private String validateImage(MultipartFile file) {
        // 1. 파일 유효성 검증
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("이미지 파일을 선택해주세요.");
        }

        // 2. 원본 파일명 추출 및 검증
        String originalName = file.getOriginalFilename();

        if (originalName == null || originalName.isBlank()) {
            throw new IllegalArgumentException("파일명이 올바르지 않습니다.");
        }

        // 3. 파일 확장자 추출 및 검증
        int dotIndex = originalName.lastIndexOf(".");
        if (dotIndex == -1 || dotIndex == originalName.length() - 1) {
            throw new IllegalArgumentException("파일 확장자가 올바르지 않습니다.");
        }
        String extension = originalName.substring(dotIndex + 1)
                .toLowerCase(Locale.ROOT);

        // 4. 허용 확장자 검사
        // Set의 contains() 메서드로 특정 값이 포함되어 있는지 확인
        // allowedExtensions.contains("jpg"); -> true
        // allowedExtensions.contains("pdf"); -> false
        Set<String> allowedExtensions = Set.of("jpg", "jpeg", "png");

        if (!allowedExtensions.contains(extension)){
            throw new IllegalArgumentException("지원하지 않는 이미지 형식입니다.");
        }

        // 5. 이미지 MIME 타입 검사
        String contentType = file.getContentType();

        Set<String> allowedContentTypes = Set.of(
                "image/jpeg",
                "image/png"
        );

        if (contentType == null || !allowedContentTypes.contains(contentType)) {
            throw new IllegalArgumentException("지원하지 않는 이미지 형식입니다.");
        }

        // 실제 이미지 데이터 검증
        validateImageContent(file, extension);

        return extension;
    }

    // 실제 파일 저장 메서드
    private String storeFile(MultipartFile file, String extension) {
        // 1. UUID를 활용한 저장 파일명 생성
        // UUID.randomUUID();  // UUID 객체 생성
        // UUID.randomUUID().toString();   // String으로 변환

        String storedName = UUID.randomUUID().toString() + "." + extension;

        // 2. 이미지 저장 폴더 생성
        Path uploadPath = Path.of(uploadDir).toAbsolutePath().normalize();

        // 3. 실제 이미지 파일 저장
        Path filePath = uploadPath.resolve(storedName);

        // 트랜잭션 롤백 시 파일 정리 작업 등록
        registerRollbackCleanup(filePath);

        try {
            Files.createDirectories(uploadPath);
            file.transferTo(filePath);
        } catch (IOException e) {
            throw new RuntimeException("이미지 파일 저장에 실패했습니다.", e);
        }

        return storedName;
    }

    /*
        * file.getInputStream() : 업로드된 파일의 실제 데이터를 읽기 위한 스트림 생성
        * ImageIO.createImageInputStream() : 이미지 처리에 사용할 수 있는 스트림 생성
        * imageInputStream == null : 이미지용 스트림 생성 실패 여부 확인
        * catch (IOException e) : 파일을 읽는 과정에서 발생하는 입출력 예외 처리
     */
    private void validateImageContent(MultipartFile file, String extension) {
        /*
            try-with-resources : 일반적인 try-catch와 달리 사용한 스트림을 작업 종료 시 자동으로 닫아주는 문법. 예외가 발생해도 자동으로 닫아줌.
         */
        try(InputStream inputStream = file.getInputStream();
            ImageInputStream imageInputStream =
                    ImageIO.createImageInputStream(inputStream)) {
            // 1. 이미지 스트림 생성 여부 확인
            if (imageInputStream == null) {
                throw new IllegalArgumentException("올바른 이미지 파일이 아닙니다.");
            }

            // 2. 이미지를 읽을 수 있는 Reader 검색
            /*
             * ImageReader : 이미지 데이터를 읽고 해석하는 객체
             * Iterator : 여러 요소를 순차적으로 탐색하는 객체
             * getImageReaders() : 해당 데이터를 읽을 수 있는 이미지 리더 검색
             * hasNext() : 사용할 수 있는 다음 요소가 존재하는지 확인
             * next() : 다음 요소를 가져옴
             */
            Iterator<ImageReader> readers =
                    ImageIO.getImageReaders(imageInputStream);

            // 3. Reader 존재 여부 확인
            if (!readers.hasNext()) {
                throw new IllegalArgumentException("올바른 이미지 파일이 아닙니다.");
            }

            // 4. ImageReader 객체 가져오기
            ImageReader reader = readers.next();

            try {
                // ImageReader에 스트림 연결
                reader.setInput(imageInputStream);

                // 5. 실제 이미지 형식 확인
                String formatName = reader.getFormatName()
                        .toLowerCase(Locale.ROOT);

                // 6. 확장자와 실제 이미지 형식 비교
                String expectedFormat = extension.equals("jpg") ? "jpeg" : extension;

                if (!formatName.equals(expectedFormat)) {
                    throw new IllegalArgumentException(
                      "파일 확장자와 실제 이미지 형식이 일치하지 않습니다."
                    );
                }

                // 7. 실제 이미지 형식과 MIME 타입 비교
                String expectedContentType = "image/" + expectedFormat;
                if (!expectedContentType.equals(file.getContentType())) {
                    throw new IllegalArgumentException(
                            "이미지 형식과 MIME 타입이 일치하지 않습니다."
                    );
                }

                /*
                    setInput()	읽을 이미지 데이터 연결
                    getWidth(0)	첫 번째 이미지의 가로 픽셀 수
                    getHeight(0)	첫 번째 이미지의 세로 픽셀 수
                 */
                // 8. 이미지 크기 확인
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                // 9. 이미지 최대 크기 제한
                /*
                    * 파일 용량과 픽셀 수를 따로 검사한 이유 : 압축된 이미지 파일의 용량이 작더라도, 실제로 이미지를 읽을 때 많은 메모리를 사용할 수 있기 때문
                    * (long)으로 형변환한 이유 : 가로와 세로를 곱할 때 int의 범위를 초과하는 오버플로우를 방지하기 위해
                    * 20_000_000은 20000000과 동일한 숫자. Java에서는 숫자의 가독성을 높이기 위해 중간에 언더바를 사용할 수 있음
                 */
                if (width > 6000 || height > 6000
                        || (long) width * height > 20_000_000) {
                    throw new IllegalArgumentException(
                            "이미지의 허용 크기를 초과했습니다."
                    );
                }

                // 10. 실제 이미지 디코딩 검증
                /*
                    왜 필요한가? :
                        지금까지는 이미지의 형식과 크기 등 이미지 정보를 확인했었음. 하지만 이미지 정보가 정상이어도 실제 이미지 데이터가 손상되어 있을 수 있음.

                        reader.read(0)은 첫 번째 이미지의 데이터를 실제로 디코딩하는 메서드. 읽는 과정에서 IOException이 발생하면 우리가 작성한 바깥쪽 catch문에서 처리할 수 있다.

                        다만 디코딩에 성공했다고 모든 손상이나 악성 데이터를 검출했다는 의미는 아님.
                 */
                reader.read(0);
            } finally {
                reader.dispose();
            }

        } catch (IOException e) {
            throw new IllegalArgumentException("이미지 파일을 읽을 수 없습니다.", e);
        }
    }

    // 트랜잭션 종료 시 파일 정리 메서드
    /*
        * registerSynchronization()	: 현재 트랜잭션에 실행할 작업 등록
        * afterCompletion() : 트랜잭션이 종료된 후 호출되는 메서드
        * STATUS_COMMITTED : 트랜잭션이 정상적으로 커밋된 상태
        * Files.deleteIfExists() : 해당 경로에 파일이 존재하면 삭제
        * log.error() : 파일 삭제 실패 시 오류 기록
        * if (status == STATUS_ROLLED_BACK) : 트랜잭션이 확실하게 롤백된 경우에만 실제 이미지 파일을 삭제한다. 종료 상태가 불명확한 경우에는 파일을 유지한다.
     */
    private void registerRollbackCleanup(Path filePath) {
        TransactionSynchronizationManager.registerSynchronization(
                // 익명 클래스 : 별도의 클래스 파일을 생성하지 않고 인터페이스를 구현해서 객체를 바로 만드는 방식.
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status == STATUS_ROLLED_BACK) {
                            try {
                                Files.deleteIfExists(filePath);
                            } catch (IOException e) {
                                log.error("이미지 파일 정리 실패: {}", filePath, e);
                            }
                        }
                    }
                }
        );
    }

    public Image replaceImage(MultipartFile file, Image image) {
        // 1. 새로운 이미지 유효성 검증
        String extension = validateImage(file);
        
        // 2. 기존 이미지 파일명 보관
        String oldStoredName = image.getStoredName();
        
        // 3. 새로운 이미지 파일 저장
        String storedName = storeFile(file, extension);
        
        // 4. 기존 Image Entity 정보 변경
        // image.update(): 트랜잭션 내부에서 조회한 영속 상태의 Entity를 변경할 예정이므로 별도의 save() 없이 변경 감지를 활용
        image.update(
                file.getOriginalFilename(),
                storedName,
                "/uploads/" + storedName
        );
        
        // 5. 커밋 성공 시 기존 파일 삭제 작업 등록
        registerCommitCleanup(oldStoredName);
        
        return image;
    }

    private void registerCommitCleanup(String oldStoredName) {
        // 1. 기존 이미지 파일의 실제 경로 생성
        Path oldFilePath = Path.of(uploadDir).toAbsolutePath().normalize().resolve(oldStoredName);
        // 2. 트랜잭션 동기화 작업 등록
        TransactionSynchronizationManager.registerSynchronization(
                // 익명 클래스 : 별도의 클래스 파일을 생성하지 않고 인터페이스를 구현해서 객체를 바로 만드는 방식.
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        // 3. 정상 커밋된 경우에만 기존 파일 삭제
                        if (status == STATUS_COMMITTED) {
                            try {
                                Files.deleteIfExists(oldFilePath);
                            } catch (IOException e) {
                                // 4. 파일 삭제 실패 시 로그 기록
                                log.error("기존 이미지 파일 정리 실패: {}", oldFilePath, e);
                            }
                        }
                    }
                }
        );
    }
}
