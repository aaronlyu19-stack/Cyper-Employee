package cn.caijiajia.customercenter.sdk;

import cn.caijiajia.customercenter.sdk.config.CustomerFeignClientConfig;
import cn.caijiajia.customercenter.sdk.logmonitor.CustomerLogMonitorService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Objects;

/**
 * 客户中心读sdk工具类
 *
 * @author 黄昊
 * @date 2024/10/29 4:13 PM
 */
@Slf4j
public class CustomerSdkReadUtil {

    private static final CustomerFeignClientConfig customerFeignClientConfig;

    private static final CustomerLogMonitorService customerLogMonitorService;

    static {
        customerFeignClientConfig = SpringBeanUtil.getBean(CustomerFeignClientConfig.class);
        customerLogMonitorService = SpringBeanUtil.getBean(CustomerLogMonitorService.class);
    }


    /**
     * 当前uid是否走灰度，需注意本方法中uid不能为空
     * 仅提供给card/personas 兜底使用
     *
     * @param feignConfigName 配置名
     * @param grayKey         uid
     * @return 是否走新客户中心
     */
    public static Boolean isReadGray(String feignConfigName, String grayKey) {
        try {
            CustomerFeignClientConfig.FeignClientConfig feignClientConfig = customerFeignClientConfig.getFeignClientConfigs().get(feignConfigName);
            if (Objects.nonNull(feignClientConfig) && feignClientConfig.isWriteGray(grayKey)) {
                ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
                HttpServletRequest request = attributes.getRequest();
                String requestURI = request.getRequestURI();
                customerLogMonitorService.readErrorAppRecord(requestURI, grayKey, ParameterThreadLocal.getRequester());
                return true;
            }
        } catch (Exception e) {
            log.warn("客户中心读灰度异常", e);
        }
        return false;
    }

}
