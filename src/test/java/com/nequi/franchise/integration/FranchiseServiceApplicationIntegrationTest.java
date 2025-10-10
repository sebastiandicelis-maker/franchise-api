package com.nequi.franchise.integration;

import com.nequi.franchise.FranchiseServiceApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = FranchiseServiceApplication.class)
@ActiveProfiles("test")
class FranchiseServiceApplicationIntegrationTest {

	@Test
	void contextLoads() {
		// This test will pass if the Spring context loads successfully with all beans configured
	}
}