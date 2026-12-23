package com.oweflow;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@IntegrationTest
class HealthEndpointTest {

	@Autowired
	private MockMvcTester mvc;

	@Test
	void reportsUp() {
		assertThat(mvc.get().uri("/actuator/health"))
				.hasStatusOk()
				.bodyJson()
				.extractingPath("$.status").isEqualTo("UP");
	}

	@Test
	void doesNotExposeOtherActuatorEndpoints() {
		assertThat(mvc.get().uri("/actuator/env")).hasStatus(404);
	}

}
