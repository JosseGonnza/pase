package io.github.jossegonnza.pase;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class PaseApplicationTests {

	@Test
	void contextLoads() {
	}

}
