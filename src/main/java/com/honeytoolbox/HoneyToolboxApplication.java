package com.honeytoolbox;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Spring Boot 启动入口。
 *
 * <p>启动类位于项目根包下，Spring 组件扫描会覆盖全部业务层；MyBatis-Plus Mapper 单独声明扫描目录，
 * 让 Web、应用服务和持久化接口都能由 Spring 容器统一装配。</p>
 */
@SpringBootApplication
@ConfigurationPropertiesScan(basePackages = "com.honeytoolbox.properties")
@MapperScan(basePackages = "com.honeytoolbox.mp.mapper")
public class HoneyToolboxApplication {
    /** 启动内嵌 Web 容器并加载应用配置。 */
    public static void main(String[] args) {
        SpringApplication.run(HoneyToolboxApplication.class, args);
    }
}
