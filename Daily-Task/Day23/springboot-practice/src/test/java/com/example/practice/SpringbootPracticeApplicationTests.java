package com.example.practice;

import com.example.practice.lifecycle.LifecycleBean;
import com.example.practice.notification.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SpringbootPracticeApplicationTests {

	@Autowired
	@Qualifier("smsService")
	private NotificationService smsService;

	@Test
	void contextLoads() {
	}

	@Test
	void smsQualifierInjectsSmsNotificationService() {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		PrintStream originalOut = System.out;
		try {
			System.setOut(new PrintStream(out));
			smsService.sendNotification("Your order has been confirmed!");
		} finally {
			System.setOut(originalOut);
		}
		assertTrue(out.toString().contains("Sending SMS: Your order has been confirmed!"));
	}

	@Test
	void lifecycleBeanTriggersPostConstructAndPreDestroy() {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		PrintStream originalOut = System.out;
		try {
			System.setOut(new PrintStream(out));
			try (AnnotationConfigApplicationContext ctx =
						 new AnnotationConfigApplicationContext(LifecycleBean.class)) {
				LifecycleBean bean = ctx.getBean(LifecycleBean.class);
				bean.run();
			}
		} finally {
			System.setOut(originalOut);
		}
		String output = out.toString();
		assertTrue(output.contains("Bean initialized"));
		assertTrue(output.contains("Application is running"));
		assertTrue(output.contains("Bean destroyed"));
	}
}
