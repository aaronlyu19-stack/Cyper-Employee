package cn.caijiajia.customercenter.sdk;

import cn.caijiajia.customercenter.sdk.config.CustomerFeignClientConfig;
import cn.caijiajia.framework.global.AppInfo;

import java.util.Map;

/**
 * 灰度判断工具类
 *
 * @author 付晓飞
 * @date 2024/11/4 14:24
 */
public class GrayUtil {
    private static CustomerFeignClientConfig customerFeignClientConfig;
    private static AppInfo appInfo;
    private static final String DEFAULT_CONFIG_KEY = "default";

    static {
        customerFeignClientConfig = SpringBeanUtil.getBean(CustomerFeignClientConfig.class);
        appInfo = SpringBeanUtil.getBean(AppInfo.class);
    }

    /**
     * 判断是否在灰度中
     * @param key   用户uid、卡 id 等
     * @return  是否在灰度中
     */
    public static boolean inGray(String key) {
        String applicationName = appInfo.getAppName();
        Map<String, CustomerFeignClientConfig.CustomerSdkGrayConfig> configs = customerFeignClientConfig.getCustomerSdkGrayConfig();
        if (configs == null || configs.isEmpty()) {
            return false;
        }
        CustomerFeignClientConfig.CustomerSdkGrayConfig config = configs.get(applicationName);
        if (config != null) {
            return config.isGray(key);
        }
        config = configs.get(DEFAULT_CONFIG_KEY);
        if (config == null) {
            return false;
        }
        return config.isGray(key);
    }

}
