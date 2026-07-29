package cn.caijiajia.channelcore.openapi.entity.nwd;

import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 你我贷借款查询响应类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/13
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NwdLendQueryResponse extends LendQueryResponse {

    private static final long serialVersionUID = 1554242662037363215L;

    /**
     * 姓名
     */
    private String name;
    /**
     * 新老客
     */
    private String CType;

    /** 还款计划明细 **/
    private List<NwdPlanResponse> repayPlans;



    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NwdPlanResponse {
        /** 第几期 **/
        private Integer periodNo;
        /** 应还款日 **/
        private Long dueTime;
        /** 借款状态 @see StagePlanStatus**/
        private String lendStatus;
        /** 逾期天数 **/
        private Integer overDueDays;
        /** 待还金额 **/
        private Integer leftAmount;
        /** 待还本金 **/
        private Integer leftPrincipal;
        /** 待还手续费 **/
        private Integer leftFee;
        /** 待还担保费 **/
        private Integer leftWarrantyFee;
        /** 待还罚息 **/
        private Integer leftInterest;
        /** 待还滞纳金 **/
        private Integer leftLateFee;
        /** 待还提前结清违约金 **/
        private Integer leftPrepaymentFee;
        /** 总期数 **/
        private Integer totalStage;

        /**
         * 渠道借款单号
         */
        private String thirdOrderNo;
    }
}
