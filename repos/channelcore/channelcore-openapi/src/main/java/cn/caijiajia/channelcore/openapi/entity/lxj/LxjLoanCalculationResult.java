package cn.caijiajia.channelcore.openapi.entity.lxj;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

/**
 * 贷款试算结果实体类
 * 包含贷款计算结果及还款计划等信息
 */
@Getter
@Setter
@NoArgsConstructor
public class LxjLoanCalculationResult {
    /**
     * 试算结果状态码
     * 1 - 试算成功
     * 2 - 试算失败
     * 注意：结果为1时业务数据才有值
     */
    private Integer result;

    /**
     * 失败原因描述
     * 当result=2时此字段必传
     */
    private String reasonDesc;

    /**
     * 借款总期数
     * 单位：期
     */
    private Integer loanTerm;

    /**
     * 借款金额
     * 单位：元（小数点后保留2位）
     */
    private BigDecimal loanAmt;

    /**
     * 借款年利率
     * 示例："0.154"表示15.4%
     */
    private String loanYearRate;

    /**
     * 计息方式
     * 1 - 按日计息
     * 2 - 按月计息
     */
    private Integer interestMethod;

    /**
     * 还款方式
     * 1 - 等本等息
     * 2 - 等额本息
     * 3 - 等额本金
     * 4 - 先息后本
     * 5 - 随借随还
     * 6 - 到期还本
     * 7 - 锁期
     */
    private Integer repayMethod;

    /**
     * 应还总金额（本金+利息+费用）
     * 单位：元（小数点后保留2位）
     */
    private BigDecimal totalAmt;

    /**
     * 应还总本金
     * 单位：元（小数点后保留2位）
     */
    private BigDecimal totalPrinAmt;

    /**
     * 应还总利息
     * 单位：元（小数点后保留2位）
     */
    private BigDecimal totalIntAmt;

    /**
     * 应还总费用
     * 单位：元（小数点后保留2位）
     */
    private BigDecimal totalFeeAmt;

    /**
     * 还款计划明细列表
     * 包含每期还款详情
     */
    private List<LoanRepayPlan> loanRepayPlanList;

    /**
     * 是否支持权益
     * Y - 支持
     * N - 不支持
     */
    private String supportPrivilege;

    /**
     * 权益名称
     * 走权益流程时必传
     */
    private String privilegeName;

    /**
     * 权益总金额
     * 当supportPrivilege=Y时必传
     * 单位：元（小数点后保留2位）
     */
    private BigDecimal privilegeTotalAmt;

    /**
     * 权益期数
     * 走权益流程时必传
     */
    private Integer privilegeTerm;

    /**
     * 权益说明
     * 权益包的详细介绍
     */
    private String privilegeDesc;

    /**
     * 权益包数据
     * 权益具体内容对象
     */
    private Object privilegeData;

    /**
     * 权益详情展示URL
     * 用于前端展示权益详情
     */
    private String privilegeDetailUrl;

    /**
     * 贷款还款计划明细实体
     * 包含每期还款的本金、利息和费用等信息^^1^^3^^
     */
    @Getter
    @Setter
    @NoArgsConstructor
    public static class LoanRepayPlan {
        /**
         * 还款期数
         * 从1开始递增
         */
        private Integer periodNo;

        /**
         * 本期还款日期
         * 格式：yyyy-MM-dd
         */
        private String repayDate;

        /**
         * 本期应还总金额
         * 单位：元（本金+利息+费用）
         */
        private BigDecimal totalAmt;

        /**
         * 本期应还本金
         * 单位：元（小数点后保留2位）
         */
        private BigDecimal prinAmt;

        /**
         * 本期应还利息
         * 单位：元（小数点后保留2位）
         */
        private BigDecimal intAmt;

        /**
         * 本期应还费用
         * 单位：元（小数点后保留2位）
         */
        private BigDecimal feeAmt;

        /**
         * 备注信息
         * 可记录特殊还款情况
         */
        private String remark;
    }

}
