package com.vision;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;

@SpringBootApplication
@EnableScheduling
@EnableEncryptableProperties
@EnableTransactionManagement
@EnableRetry
public class VisionStudioSSBI {

	/*@Autowired
	public static ApplicationContext appContext;

	@Autowired
	DataSource datasource;

	@Value("${vision.allowed.origin}")
	private String[] allowedOrgin;

	@Bean
	public CommandLineRunner commandLineRunner(ApplicationContext appContext) {
		this.appContext = appContext;
		return args -> {
		};
	}

	@Bean
	public WebMvcConfigurer corsConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry registry) {
				registry.addMapping("/**").allowedOrigins(allowedOrgin)
						.allowedHeaders(CrossOrigin.DEFAULT_ALLOWED_HEADERS)
						.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS").maxAge(3600L);
			}
		};
	}*/

	public static void main(String[] args) {
		SpringApplication.run(VisionStudioSSBI.class, args);
	}

}
