package com.flashsale.booking;

import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
class BookingApplicationTests {
	@DynamicPropertySource
	static void loadEnv(DynamicPropertyRegistry registry) {

		Dotenv dotenv = Dotenv.configure()
				.ignoreIfMissing()
				.load();

		dotenv.entries().forEach(e ->
				registry.add(e.getKey(), e::getValue)
		);
	}

	@Test
	void contextLoads() {
	}

}
