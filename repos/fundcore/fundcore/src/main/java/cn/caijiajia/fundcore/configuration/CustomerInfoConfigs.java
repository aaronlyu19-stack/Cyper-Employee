package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundcore.bo.config.CustomerInfoConfig;
import lombok.Getter;

import java.util.List;
import java.util.Map;

/**
 * 客户信息配置
 *
 * @author liuchenglong
 * @date 2021/07/30/11:05 上午
 */
@Getter
@AppConf
public class CustomerInfoConfigs {


    /**
     * 支持客户信息变更通知的资方
     */
    @ConfElement(name = "fundcore_customer_info_update_notify_support_banks")
    private List<String> customerInfoUpdateSupportBanks;

    /**
     * 客户信息变对应资方组装 service 映射
     * key：bank or bank.assetId
     * value: assemble Service Name
     */
    @ConfElement(name = "fundcore_customer_info_assemble_service_mapping")
    private Map<String, CustomerInfoConfig> customerInfoAssembleServiceMapping;

    /**
     * 客户信息更新重复请求间隔单位（秒）
     */
    @ConfElement(name = "fundcore_customer_info_update_repeat_request_interval")
    private Integer customerInfoUpdateRepeatRequestInterval;
}
