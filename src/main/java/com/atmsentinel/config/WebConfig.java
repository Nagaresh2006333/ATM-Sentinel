
package com.atmsentinel.config;

import com.atmsentinel.security.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {

 private final AuthInterceptor auth;

 public WebConfig(AuthInterceptor auth) {
  this.auth = auth;
 }

 @Override
 public void addInterceptors(InterceptorRegistry registry) {
  registry.addInterceptor(auth)
          .addPathPatterns("/api/**")
          .excludePathPatterns(
                  "/api/health",
                  "/api/auth/**"
          );
 }

 @Override
 public void addCorsMappings(CorsRegistry registry) {
  registry.addMapping("/api/**")
          .allowedOriginPatterns(
                  "http://localhost:*",
                  "http://127.0.0.1:*"
          )
          .allowedMethods(
                  "GET", "POST", "PUT",
                  "PATCH", "DELETE", "OPTIONS"
          )
          .allowedHeaders("*");
 }
}
