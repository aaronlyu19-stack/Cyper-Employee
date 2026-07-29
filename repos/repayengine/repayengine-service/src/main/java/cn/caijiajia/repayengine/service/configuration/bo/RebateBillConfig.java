package cn.caijiajia.repayengine.service.configuration.bo;

import lombok.Getter;
import lombok.Setter;

/**
 * 优惠券提现相关配置
 *
 * @author GengZhuozhuo
 * @date 2021-06-04
 */
@Getter
@Setter
public class RebateBillConfig {

    /**
     * 打款延迟时长，单位：hour，默认24小时
     */
    private Long rebateDelayHourDuration = 1L;


    /**
     * 优惠券返现开关,true-开，false-关闭
     */
    private Boolean rebateBillSwitch = true;

    /**
     * 优惠返现最小金额
     */
    private Integer rebateBillMinAmt = 1;

    /**
     * 创建event数据minTime差距时长，单位：s，默认1s
     */
    private Long rebateEventBeforeDurationTime = 1L;

    /**
     * 返现出款最大金额
     */
    // private Integer rebateBillMaxAmt = 1000;

}
