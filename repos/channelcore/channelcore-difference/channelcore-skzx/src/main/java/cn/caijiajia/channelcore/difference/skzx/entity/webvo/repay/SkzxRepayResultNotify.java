package cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.ServiceFeePlanInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.BankCardInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.PlanInfo;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/11/6 17:12
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxRepayResultNotify extends RestFulRequestBody {
    private static final long serialVersionUID = -8312967025283591042L;
    /**
     * 用户 ID
     * 智信引擎分配的合作方用户 ID
     */
    private String userId;

    /**
     * 试算申请单号
     * 智信引擎还款申请单号
     */
    private String repayApplyNo;

    /**
     * 智信引擎申 请单号
     */
    private String loanApplyNo;

    /**
     * 合作方还款单号
     * 合作方内部还款申请单号
     */
    private String partnerRepayNo;

    /**
     * 合作方借款流水
     * 合作方内部借款申请单号，多用 于问题排查
     */
    private String partnerLoanNo;

    /**
     * 还款时间
     * 格式： yyyyMMddHHmmss
     */
    private String repayTime;

    /**
     * 还款类型
     * 1 按期还款 2 提前结清
     * 3 按金额还款 4 代偿还款
     */
    private String repayType;

    /**
     * 还款状态
     * S 还款成功 F 还款失败 PS 部分还款成功
     */
    private String repayStatus;

    /**
     * 原因码
     */
    private String reasonCode;

    /**
     * 原因描述
     * 失败有值
     */
    private String reasonMsg;

    /**
     * 银行卡信息
     */
    private BankCardInfo bankCardInfo;

    /**
     * 应还总额
     * 应扣客户的金额
     * <p>
     * repayStatus 成功有值，没有此费 用项则为 0
     */
    @Builder.Default
    private String totalAmtDue = "0.00";

    /**
     * 实还总额
     * 实扣客户的金额
     * <p>
     * repayStatus 成功有值，没有此费 用项则为 0
     */
    @Builder.Default
    private String totalAmt = "0.00";

    /**
     * 分润金额
     * 分润给智信引擎的金额
     * repayStatus 成功有值，没有此费 用项则为 0
     */
    @Builder.Default
    private String shareAmt = "0.00";

    /**
     * 实还本金
     * 本次还款分配，本金部分
     * repayStatus 成功有值，没有此费 用项则为 0
     */
    @Builder.Default
    private String prinAmt = "0.00";

    /**
     * 实还利息
     * 本次还款分配，利息部分
     * repayStatus 成功有值，没有此费 用项则为 0
     * 如有减免金额，该字段为减免后的 金额
     */
    @Builder.Default
    private String intAmt = "0.00";

    /**
     * 实还罚息
     * 本次还款分配，罚息部分
     * repayStatus 成功有值，没有此费 用项则为 0
     */
    @Builder.Default
    private String ointAmt = "0.00";

    /**
     * 实还手续费
     * 本次还款分配，手续费部分
     * repayStatus 成功有值，没有此费则为 0
     */
    @Builder.Default
    private String feeAmt = "0.00";

    /**
     * 实还违约金
     * 本次还款分配，违约金部分
     * repayStatus 成功有值，没有此费 用项则为 0
     */
    @Builder.Default
    private String lateFeeAmt = "0.00";

    /**
     * 其他实还
     * 本次还款分配，其他费用
     * repayStatus 成功有值，没有此费 用项则为 0
     */
    @Builder.Default
    private String otherAmt = "0.00";

    /**
     * 减免金额
     * 本次还款分配，减免金额
     * repayStatus 成功有值，没有此费 用项则为 0
     */
    @Builder.Default
    private String deductAmt = "0.00";

    /**
     * 担保费
     * 本次还款分配，减免金额
     * repayStatus 成功有值，没有此费 用项则为 0
     */
    @Builder.Default
    private String guaranteeAmt = "0.00";

    /**
     * 咨 询 费 ( 担 保)
     * result 成功有值，没有此费用项， 则为 0
     */
    @Builder.Default
    private String adviceAmt = "0.00";

    /**
     * 保险费
     * result 成功有值，没有此费用项， 则为 0
     */
    @Builder.Default
    private String insureAmt = "0.00";

    /**
     * 借据信息
     */
    private LoanInfoSync loanInfo;

    /**
     * 还款计划
     */
    private List<PlanInfo> planInfoList;

    /**
     * 实还权益费
     */
    private String serviceFeeAmt = "0.00";

    /**
     * 权益还款计划
     */
    private List<ServiceFeePlanInfo> serviceFeePlanInfoList;

    /**
     * 权益费标识
     * ONLY:仅仅还权益费
     * NON:不含权益费
     * 默认 NON
     */
    private String serviceFeeRpyFlag;
}
