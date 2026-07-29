package cn.caijiajia.channelcoreapi.api.handler.bean.lend;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.domain.equity.EquityLendTrialBO;
import cn.caijiajia.channelcoreapi.domain.lend.BankArea;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 借款试算响应参数
 *
 * @author liuchenglong
 * @date 2025-02-14 16:34
 */
@Getter
@Setter
@Accessors(chain = true)
public class LendTrialResp extends BaseResp {

    private static final long serialVersionUID = -66143192685155699L;
    /**
     * 总期数
     */
    private Integer totalStage;

    /**
     * 年化利率
     */
    private BigDecimal interestRate;

    /**
     * 应还总金额
     */
    private Integer amount;

    /**
     * 应还本金
     */
    private Integer principal;

    /**
     * 应还利息
     */
    private Integer fee;

    /**
     * 应还担保费
     */
    private Integer warrantyFee;

    /**
     * 资金方
     */
    private String bank;

    /**
     * 资方所在区域
     */
    private BankArea bankAreas;

    /**
     * 分期计划列表
     */
    private List<RepayPlan> repayPlanList;

    /**
     * 渠道权益
     */
    private EquityLendTrialBO equityLendTrialInfo;

    /**
     * 分期计划
     */
    @Getter
    @Setter
    @ToString
    public static class RepayPlan implements Serializable {

        private static final long serialVersionUID = 421752212990896309L;

        /**
         * 期数
         */
        private Integer stageNo;

        /**
         * 应还款日
         */
        private Long dueDate;

        /**
         * 应还总金额
         */
        private Integer amount;

        /**
         * 应还本金
         */
        private Integer principal;

        /**
         * 应还利息
         */
        private Integer fee;

        /**
         * 应还担保费
         */
        private Integer warrantyFee;
    }

}
