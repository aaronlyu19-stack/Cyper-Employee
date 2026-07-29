package cn.caijiajia.feecalculator.base;

import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bankgateway.rpc.configuration.BankProxyConfigs;
import cn.caijiajia.feecalculator.base.mock.*;
import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.guardplus.core.handler.BlockHandlerManager;
import cn.caijiajia.guardplus.core.manager.GuardConfigManager;
import cn.caijiajia.guardplus.core.manager.rule.GuardDegradeRuleManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Auther: houjun
 * @Date: 2020/5/11 14:17
 * @Description:
 */
@Configuration
public class UTBeanConfig {

    @Bean(name = "bankGateWayClient")
    public BankGateWayClient bankGateWayClient() throws Exception {
        return new BankGateWayClientMock().getObject();
    }

    @Bean(name = "bankGatewayProxyService")
    public BankGatewayProxyService bankGatewayProxyService() throws Exception {
        return new BankGatewayProxyServiceMock().getObject();
    }

//    @Bean(name = "serviceMetrics")
//    public ServiceMetrics serviceMetrics() throws Exception {
//        return new ServiceMetricsMock().getObject();
//    }

    @Bean(name = "bankProxyConfigs")
    public BankProxyConfigs bankProxyConfigs() throws Exception {
        return new BankProxyConfigsMock().getObject();
    }

//    @Bean(name = "routeProxy")
//    public RouteProxy routeProxy() throws Exception {
//        return new RouteProxyMock().getObject();
//    }

    @Bean(name = "guardConfigManager")
    public GuardConfigManager guardConfigManager() throws Exception {
        return new GuardConfigManagerMock().getObject();
    }

    @Bean(name = "guardDegradeRuleManager")
    public GuardDegradeRuleManager guardDegradeRuleManager() throws Exception {
        return new GuardDegradeRuleManagerMock().getObject();
    }

    @Bean(name = "blockHandlerManager")
    public BlockHandlerManager blockHandlerManager() throws Exception {
        return new BlockHandlerManagerMock().getObject();
    }

//    public ConsulDiscoveryProperties consulDiscoveryProperties() throws Exception{
//
//    }

}
