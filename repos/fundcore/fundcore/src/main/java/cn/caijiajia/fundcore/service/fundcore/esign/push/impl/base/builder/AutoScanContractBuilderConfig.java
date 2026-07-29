package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.builder;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import static org.springframework.context.annotation.FilterType.ASSIGNABLE_TYPE;

@Configuration
@ComponentScan(value = "cn.caijiajia",includeFilters = @ComponentScan.Filter(type = ASSIGNABLE_TYPE,value = ContractBuilderAdapter.class))
public class AutoScanContractBuilderConfig {
}
