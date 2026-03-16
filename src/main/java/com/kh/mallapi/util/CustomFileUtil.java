package com.kh.mallapi.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import net.coobird.thumbnailator.Thumbnails;

@Component
@Log4j2
@RequiredArgsConstructor
public class CustomFileUtil {

	@Value("${com.kh.upload.path}")
	private String uploadPath;

	// 파일 업로드용 폴더가 없으면 자동으로 생성하는 초기화 로직
	// 생성자 → 의존성 주입(DI) → @PostConstruct 메서드 실행
	// uploadPath 값이 주입된 이후에 실행됨.
	@PostConstruct // CustomFileUtil 객체가 로드되면 init() 자동으로 실행
	public void init() {
		File tempFolder = new File(uploadPath);
		if (tempFolder.exists() == false) {
			tempFolder.mkdir();
		}
		// 경로 설정 및 로그 출력
		uploadPath = tempFolder.getAbsolutePath();
		log.info("tempFolder.getAbsolutePath()" + uploadPath);
	}

	// 사용자가 업로드한 리스트파일들을 내장폴더에 중복되지않는 랜덤파일명으로 변경해서 저장하고, 파일명들을 리스트에 저장해서 리턴
	public List<String> saveFiles(List<MultipartFile> files) throws RuntimeException {
		// 파일명 저장
		List<String> uploadNames = new ArrayList<>();
		
		if (files == null || files.isEmpty()) {
			uploadNames.add("default.jpg");
			return uploadNames;
		}
		

		for (MultipartFile multipartFile : files) {
			// savedName = "중복되지 않는 파일명" + "original파일명"
			String savedName = UUID.randomUUID().toString() + "_" + multipartFile.getOriginalFilename();
			// 경로 저장
			Path savePath = Paths.get(uploadPath, savedName);

			try {
				// 사용자가 업로드한 파일 복사
				Files.copy(multipartFile.getInputStream(), savePath);
				String contentType = multipartFile.getContentType();
				// 이미지타입여부 확인
				if (contentType != null && contentType.startsWith("image")) {
					// 썸네일파일명 생성 => C:\SpringB~~\ upload\s_sksdflskdfsdf_kitten.jpg
					Path thumbnailPath = Paths.get(uploadPath, "s_" + savedName);
					// 원본파일을 가로,세로 (400,400) 사이즈로 썸네일파일에 저장
					Thumbnails.of(savePath.toFile()).size(400, 400).toFile(thumbnailPath.toFile());
				}
				// []에 저장
				uploadNames.add(savedName);
			} catch (IOException e) {
				throw new RuntimeException("File save error: " + e.getMessage());
			}
		}
		return uploadNames;
	}

	// 브라우저에 이미지를 보여주는 기능
	public ResponseEntity<Resource> getFile(String fileName) {
		Resource resource = new FileSystemResource(uploadPath + File.separator + fileName);
		if (!resource.exists()) {
			resource = new FileSystemResource(uploadPath + File.separator + "default.jpg");
		}
		// 웹브라우저에 보낼 header
		HttpHeaders headers = new HttpHeaders();
		try {
			// Files.probeContentType()은 파일 경로를 분석하여 MIME 타입을 자동 감지 jpg → image/jpeg, png →
			// image/png pdf → application/pdf 이 정보를 HTTP 응답 헤더에 Content-Type으로 추가한다
			headers.add("Content-Type", Files.probeContentType(resource.getFile().toPath()));
		} catch (Exception e) {
			return ResponseEntity.internalServerError().build();
		}

		return ResponseEntity.ok().headers(headers).body(resource);
	}

	public void deleteFiles(List<String> fileNames) {
		if (fileNames == null || fileNames.size() == 0) {
			return;
		}
		fileNames.forEach(fileName -> {
			// 썸네일이 있는지 확인하고 삭제
			String thumbnailFileName = "s_" + fileName;
			// 썸네일 이미지 경로
			Path thumbnailPath = Paths.get(uploadPath, thumbnailFileName);
			// 원본 이미지 경로
			Path filePath = Paths.get(uploadPath, fileName);
			try {
				Files.deleteIfExists(filePath);
				Files.deleteIfExists(thumbnailPath);
			} catch (IOException e) {
				throw new RuntimeException(e.getMessage());
			}
		});
	}
}
