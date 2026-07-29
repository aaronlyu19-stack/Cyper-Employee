package cn.caijiajia.fundcore.bo.common;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 保单号同步信息参数类
 *
 * @Author wangjingyuan
 * @Date 2019-04-11 18:56
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
public class InsurancePolicyNmSyncInfoBo {

    /**
     * 资方
     */
    private String bank;

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 放款申请流水号
     */
    private String applyNo;

    /**
     * 借据号
     */
    private String loanNo;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 保单号
     */
    private String insurancePolicyNm;
}
