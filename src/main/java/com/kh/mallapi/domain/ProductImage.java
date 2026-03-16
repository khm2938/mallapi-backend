package com.kh.mallapi.domain;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Embeddable
@Getter 
@ToString 
@Builder 
@AllArgsConstructor 
@NoArgsConstructor
public class ProductImage {
	// 참조키 : pno
	private String fileName; // 이미지 파일명
	private int ord; // 이미지파일 순서

	public void setOrd(int ord) {
		this.ord = ord;
	}
}
