package com.shashank.expense_splitter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.TimeZone;

@SpringBootApplication
public class ExpenseSplitterApplication {

	public static void main(String[] args) {
		// Run in UTC; the Docker Postgres image rejects old zone names like Asia/Calcutta
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		SpringApplication.run(ExpenseSplitterApplication.class, args);
	}

}
