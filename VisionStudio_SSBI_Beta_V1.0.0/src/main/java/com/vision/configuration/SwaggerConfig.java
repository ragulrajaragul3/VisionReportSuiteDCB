package com.vision.configuration;

import org.springframework.context.annotation.Configuration;

@Configuration
//@EnableSwagger2
public class SwaggerConfig {
	/*@Bean
	public Docket productApi() {
		return new Docket(DocumentationType.SWAGGER_2)
				.select()
				.apis(RequestHandlerSelectors.basePackage("com.vision"))
				//.paths(Predicates.not(PathSelectors.regex("/options-controller.*"))).build().apiInfo(metaData());
				//  .paths(Predicates.not(PathSelectors.regex("/OptionsController.*"))).build().apiInfo(metaData());
				.paths(PathSelectors.ant("/**")).build().apiInfo(metaData());
				.select()
			    .apis(RequestHandlerSelectors.any())
			    .paths(PathSelectors.any())
			    .build()
			    .pathMapping("/");
	}*/
	
	/*@Bean
    public Docket api() {
        return new Docket(DocumentationType.SWAGGER_2)
            .select()
            .apis(RequestHandlerSelectors.basePackage("com.vision.controller")) // Your controller package
            .paths(PathSelectors.any())
            .build();
    }
	

	private ApiInfo metaData() {
		ApiInfo apiInfo = new ApiInfo("Vision Report-Suite REST API", "Spring Boot REST API for Vision Report-Suite", "1.0",
				"Terms of service", new Contact("Sunoida", "", "sunoidaSupport@sunoida.com"),
				null, null);
		return apiInfo;
	}*/
	/*private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
            .title("Your API Documentation")
            .description("Description of your API")
            .version("1.0")
            .build();
    }*/
	
}