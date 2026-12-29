package com.xifeng.fxh;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 凤香荟后端启动类
 */
@SpringBootApplication
@MapperScan("com.xifeng.fxh.mapper")
public class FxhApplication {

    public static void main(String[] args) {
        SpringApplication.run(FxhApplication.class, args);
    }
}
