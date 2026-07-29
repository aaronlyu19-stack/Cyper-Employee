package cn.caijiajia.customercenter.base.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import com.google.common.collect.Maps;
import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 公共的配置信息
 *
 * @author 付晓飞
 * @date 2024/5/14 5:26 下午
 */
@AppConf
@Getter
public class CommonConfigs {

    /**
     * 业务场景可操作的应用列表
     */
    @ConfElement(name = "customercenter_scene_enable_operation_applications")
    private Map<String, List<String>> sceneEnableOperationApplications = new HashMap<>(0);

    /**
     * 缓存过期时间
     */
    @ConfElement(name = "customercenter_cache_timeout_seconds")
    private Integer cacheTimeoutSeconds = 300;

    /**
     * 渠道转换mapper
     */
    @ConfElement(name = "customercenter_channel_convert_mapper")
    private Map<String, ChannelProperties> channelConvertMapper = new HashMap<>(0);

    /**
     * 客户中心是否是多主体建设
     */
    @ConfElement(name = "${spring.application.name}_is_cqxd_or_zhx")
    private Integer isCqxdOrZhx = 0;

    /**
     * 客户中心客户号生成开关
     */
    @ConfElement(name = "customercenter_customer_no_create_switch")
    private Map<String, Boolean> customerNoSwitch = Maps.newHashMap();

    /**
     * 数禾客户中心注销执行开关
     */
    @ConfElement(name = "customer_close_gray_config")
    private int customerCloseGrayConfig = 0;

}
