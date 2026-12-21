package com.shashank.expense_splitter;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestDatabaseConfig.class)
class ExpenseSplitterApplicationTests {

	@Test
	void contextLoads() {
	}

}
