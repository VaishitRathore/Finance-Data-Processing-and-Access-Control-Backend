package task.demo;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Disabled("Requires a live PostgreSQL instance running locally. Re-enable when testing with a DB.")
class DemoApplicationTests {

	@Test
	void contextLoads() {
	}

}
