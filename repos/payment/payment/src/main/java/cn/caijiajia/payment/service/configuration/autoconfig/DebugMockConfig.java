package cn.caijiajia.payment.service.configuration.autoconfig;

import cn.caijiajia.payment.service.manage.payconfig.ILocalPathMockService;
import cn.caijiajia.payment.service.manage.payconfig.impl.LocalPathMockServiceImpl;
import cn.caijiajia.payment.util.PayLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * 本地本地调试个性化配置，只可用于本地调试，会打印error日志用于环境运行时提醒
 *
 * @author liMingLiang
 * @date 2019-08-14
 */
@Slf4j
@Configuration
@Profile("local")
@ConditionalOnProperty(name = "payment.debug.localpath.mock", havingValue = "LocalPathMockEnabled")
public class DebugMockConfig {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Bean
    public ILocalPathMockService localPathMockService() {
        PAY_LOG.error(null, "本地mock已开启，此配置绝不可在非本地调试环境开启");
        return new LocalPathMockServiceImpl();
    }
}
