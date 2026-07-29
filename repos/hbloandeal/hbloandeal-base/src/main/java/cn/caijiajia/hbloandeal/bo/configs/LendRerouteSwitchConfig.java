package cn.caijiajia.hbloandeal.bo.configs;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @ClassName LendRerouteSwitchConfig
 * @Description 借款二次路由对应项开关
 * @Author wangzhenbin
 * @Date 2019/4/3 11:19 AM
 * @Version 1.0
 **/
@Setter
@Getter
@ApiModel("借款二次路由对应项开关")
public class LendRerouteSwitchConfig {

    @ApiModelProperty("分期-二次路由开关")
    private Boolean stageSupportReroute = true;

    @ApiModelProperty("还款方式-二次路由开关")
    private Boolean repaymentWaySupportReroute;

    @ApiModelProperty("优惠券-二次路由开关")
    private Boolean couponSupportReroute;
}
