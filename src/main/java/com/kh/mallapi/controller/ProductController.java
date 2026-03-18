package com.kh.mallapi.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.kh.mallapi.dto.PageRequestDTO;
import com.kh.mallapi.dto.PageResponseDTO;
import com.kh.mallapi.dto.ProductDTO;
import com.kh.mallapi.service.ProductService;
import com.kh.mallapi.util.CustomFileUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@RestController
@RequiredArgsConstructor
@Log4j2
@RequestMapping("/api/products")
public class ProductController {
	private final CustomFileUtil fileUtil;
	private final ProductService productService;

	@PostMapping("/")
	public Map<String, Long> register(ProductDTO productDTO) {
		log.info("rgister: " + productDTO);
		// 첨부된파일
		List<MultipartFile> files = productDTO.getFiles();
		// 첨부파일 이름
		List<String> uploadFileNames = fileUtil.saveFiles(files);
		// 업로드된 파일을 중복되지않는 파일명으로 리스트 productDTO 저장
		productDTO.setUploadFileNames(uploadFileNames);
		log.info(uploadFileNames);
		// 서비스 호출
		Long pno = productService.register(productDTO);
		try {
			Thread.sleep(200);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		return Map.of("result", pno);
	}

	@GetMapping("/view/{fileName}")
	public ResponseEntity<Resource> viewFileGET(@PathVariable String fileName) {
		return fileUtil.getFile(fileName);
	}

	@PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_ADMIN')") // 임시 권한 설정 
	@GetMapping("/list")
	public PageResponseDTO<ProductDTO> list(PageRequestDTO pageRequestDTO) {
		log.info("list............." + pageRequestDTO);
		try {
			Thread.sleep(200);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		return productService.getList(pageRequestDTO);
	}

	@GetMapping("/{pno}")
	public ProductDTO read(@PathVariable(name = "pno") Long pno) {
		return productService.get(pno);
	}

	@PutMapping("/{pno}")
	public Map<String, String> modify(@PathVariable(name = "pno") Long pno, ProductDTO productDTO) {
		// 수정할 상품 가져오기
		productDTO.setPno(pno);
		// 수정전 상품 데이터 조회
		ProductDTO oldProductDTO = productService.get(pno);

		// 기존파일들 (데이터베이스에 존재하는 파일들-수정 과정에서 삭제되었을 수 있음)
		List<String> oldFileNames = oldProductDTO.getUploadFileNames();

		// 새로 업로드 해야 하는 파일들
		// 1. 기존파일유지 + 새로운파일 추가
		// 2. 기존파일삭제 + 새로운파일 추가
		// 3. 기존파일유지 + 새로운파일 추가 없음
		// 4. 기존파일삭제 + 새로운파일 추가 없음
		List<MultipartFile> files = productDTO.getFiles();

		// 새로 업로드되어서 만들어진 파일 이름들
		List<String> currentUploadFileNames = null;
		// 수정하고자하는 업로드파일이 하나도 없어도 빈파일에 이름을 붙여서 파일을 하나 생성하기 때문에 방어필요
		if (files != null && !files.get(0).isEmpty()) {
			currentUploadFileNames = fileUtil.saveFiles(files);
		}

		// 화면에서 변화 없이 계속 유지된 파일들
		List<String> uploadedFileNames = productDTO.getUploadFileNames();
		// 유지되는 파일들 + 새로 업로드된 파일 이름들이 저장해야 하는 파일 목록이 됨
		if (currentUploadFileNames != null && !currentUploadFileNames.isEmpty()) {
			uploadedFileNames.addAll(currentUploadFileNames);
		}
		// 수정 작업
		productService.modify(productDTO);

		// 삭제 대상 파일 필터링
		if (oldFileNames != null && oldFileNames.size() > 0) {
			// 지워야 하는 파일 목록 찾기
			// 예전 파일들 중에서 지워져야 하는 파일이름들
			List<String> removeFiles = oldFileNames.stream()
					.filter(fileName -> uploadedFileNames.indexOf(fileName) == -1).collect(Collectors.toList());
			// 실제 파일 삭제
			fileUtil.deleteFiles(removeFiles);
		}
		return Map.of("RESULT", "SUCCESS");
	}

	@DeleteMapping("/{pno}")
	public Map<String, String> remove(@PathVariable("pno") Long pno) {
		// 삭제해야 할 파일들 조회
		List<String> oldFileNames = productService.get(pno).getUploadFileNames();
		// 테이블 flag = true => false update
		productService.remove(pno);
		fileUtil.deleteFiles(oldFileNames);
		return Map.of("RESULT", "SUCCESS");
	}
}
