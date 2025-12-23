package ssafy.project.alkkagi.commons.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.config.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Bean
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 모든 경로에 대해
                .allowedOrigins("http://localhost:5173") // 허용할 도메인
                .allowedOrigins("https://localhost:5173") // 허용할 도메인
                .allowedOrigins("https://alkkagi.shop") // 허용할 도메인
                .allowedOrigins("https://www.alkkagi.shop") // 허용할 도메인
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS") // 허용할 HTTP 메서드
                .allowedHeaders("*") // 허용할 헤더
                .allowCredentials(true) // 쿠키 인증 허용 여부
                .maxAge(3600); // 프리플라이트(Preflight) 요청 캐싱 시간
    }
}