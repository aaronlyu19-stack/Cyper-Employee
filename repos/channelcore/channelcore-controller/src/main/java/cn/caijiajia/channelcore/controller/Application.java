package cn.caijiajia.channelcore.controller;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.ImportResource;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = "cn.caijiajia", excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "cn.caijiajia.channelcore.module.*"))
@MapperScan(basePackages = {"cn.caijiajia.channelcore.repository.mapper"})
@ImportResource("classpath:applicationContext.xml")
@ServletComponentScan
public class Application {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(Application.class);
        application.run(args);
    }

}
