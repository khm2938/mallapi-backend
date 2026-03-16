package com.kh.mallapi.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RootConfig {
	@Bean
	public ModelMapper getMapper() {
		ModelMapper modelMapper = new ModelMapper();
		modelMapper.getConfiguration().setFieldMatchingEnabled(true) // 이름 일치 매칭조건
				.setFieldAccessLevel(org.modelmapper.config.Configuration.AccessLevel.PRIVATE) // private 접근제어조건
				.setMatchingStrategy(MatchingStrategies.LOOSE); // 필드이름 약간 달라도 비슷하면 매칭조건
		return modelMapper;
	}
}
