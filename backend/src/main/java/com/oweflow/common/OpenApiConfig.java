package com.oweflow.common;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class OpenApiConfig {

	@Bean
	OpenAPI openApi() {
		return new OpenAPI().info(new Info()
				.title("OweFlow API")
				.description("Split expenses within a group. All amounts are integers in the smallest "
						+ "currency unit, for example cents.")
				.version("v1"));
	}

}
