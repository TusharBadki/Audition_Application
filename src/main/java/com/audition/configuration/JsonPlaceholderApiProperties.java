package com.audition.configuration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "api.jsonplaceholder")
@Getter
@Setter
public class JsonPlaceholderApiProperties {

    private String baseUrl;
    private String postsPath;
    private String commentsPath;
}