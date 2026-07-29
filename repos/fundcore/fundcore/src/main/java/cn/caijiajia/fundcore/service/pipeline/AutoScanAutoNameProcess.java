package cn.caijiajia.fundcore.service.pipeline;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import static org.springframework.context.annotation.FilterType.ASSIGNABLE_TYPE;

@Configuration
@ComponentScan(value = "cn.caijiajia",includeFilters = @ComponentScan.Filter(type = ASSIGNABLE_TYPE,value = AutoNameProcess.class))
public class AutoScanAutoNameProcess {
}
