package com.example.marketing;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Wird in der CI-Pipeline deaktiviert, da keine Datenbank verfügbar ist")
class MarketingApplicationTests {

	@Test
	void contextLoads() {
	}

}