package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class CreditRepayBo {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 还款订单号
     */
    private String orderNo;

    /**
     * 支持的资方类型
     */
    private String bank;

    /**
     * 借据编号
     */
    private String loanNo;
    /**
     * 还款金额
     */
    private Integer repayTotal;

    /**
     * 还款期数
     */
    private Integer repayTerm;

    /**
     * 还款卡号
     */
    private String cardNo;

    /**
     * 还款账号
     */
    private String accountNo;

    /**
     * 还款计划订单号
     */
    private List<RepayReq.StagePlanBo> stagePlan;

    /**
     * 还款类型
     */
    private String repayType;

    /**
     * 复利
     */
    private Integer fee;
    /**
     * 流水号
     */
    private String applyNo;

    /**
     * 期数数组
     */
    private List<Integer> stages;

    /**
     * 还款模式
     */
    private String repayModeCode;
}
