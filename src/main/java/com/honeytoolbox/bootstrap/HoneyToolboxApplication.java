package com.honeytoolbox.bootstrap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

/**
 * Spring Boot 启动入口。
 *
 * <p>组件扫描限定在项目根包下，MyBatis Mapper 则单独声明扫描目录，
 * 让 Web、应用服务和持久化接口都能由 Spring 容器统一装配。</p>
 */
@SpringBootApplication(scanBasePackages = "com.honeytoolbox")
@MapperScan(basePackages = {
        "com.honeytoolbox.job.infrastructure.persistence",
        "com.honeytoolbox.tool.catalog.infrastructure.persistence"
})
public class HoneyToolboxApplication {
    /** 启动内嵌 Web 容器并加载应用配置。 */
    public static void main(String[] args) {
        SpringApplication.run(HoneyToolboxApplication.class, args);
    }
}
