package com.museum;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.museum.mapper")
public class MuseumApplication {
    public static void main(String[] args) {
        SpringApplication.run(MuseumApplication.class, args);
        System.out.println("========================================");
        System.out.println("  博物馆文物管理系统后端启动成功！");
        System.out.println("  端口: 8088");
        System.out.println("  API 文档: http://localhost:8088/");
        System.out.println("========================================");
    }
}
