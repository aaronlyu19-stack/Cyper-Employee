package cn.caijiajia.customercenter.customer.configuration;

import cn.caijiajia.switchs.starter.annotation.SwitchConf;
import cn.caijiajia.switchs.starter.annotation.SwitchElement;
import lombok.Getter;

/**
 * 客户中心开关配置
 *
 * @author 付晓飞
 * @date 2025/5/21 15:09
 */
@Getter
@SwitchConf
public class CustomerSwitchConfigs {

    /**
     * 查询客户信息优化开关: 0 关闭 | 1 开启
     */
    @SwitchElement(name = "customer_query_customer_info_switch")
    private int queryCustomerInfoSwitch = 0;

    /**
     * 用户状态验证开关: 0 关闭 | 1 开启
     */
    @SwitchElement(name = "customer_user_status_verify_switch")
    private int userStatusVerify = 0;

    /**
     * by channel查询用户开关: 0 关闭 | 1 开启
     */
    @SwitchElement(name = "${spring.application.name}_user_query_by_channel_switch")
    private int userQueryByChannelSwitch = 0;

}
