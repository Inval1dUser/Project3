package com.carddraft.draftsim;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource("classpath:test-db.properties")
class DraftsimApplicationTests {

	@Test
	void contextLoads() {
	}

}
