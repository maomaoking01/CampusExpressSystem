package com.campus.express;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * 校园快递驿站取件与寄件管理系统 启动类
 * 继承 SpringBootServletInitializer 以支持外部 Tomcat（war 部署 / Smart Tomcat）
 */
@SpringBootApplication
@MapperScan("com.campus.express.mapper")
public class CampusExpressApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(CampusExpressApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(CampusExpressApplication.class, args);
    }
}
