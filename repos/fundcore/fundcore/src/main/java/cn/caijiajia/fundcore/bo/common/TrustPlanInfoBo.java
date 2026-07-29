package cn.caijiajia.fundcore.bo.common;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 信托计划信息参数类
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 16:43
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
public class TrustPlanInfoBo {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 资方编码
     */
    private String bank;

    /**
     * 授信金额（单位：分）
     */
    private Integer creditAmt;

}
