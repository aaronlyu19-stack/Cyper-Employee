package cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:32
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxRepayTrialRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1950655397458926622L;
    /**
     * 用户 ID
     * 智信引擎分配的合作方用户 ID
     */
    @NotBlank(message = "用户ID必填")
    private String userId;

    /**
     * 试算申请单号
     * 智信引擎还款申请单号
     */
    @NotBlank(message = "试算申请单号必填")
    private String repayApplyNo;

    /**
     * 申请单号
     * 智信引擎借款申请单号
     */
    @NotBlank(message = "申请单号必填")
    private String loanApplyNo;

    /**
     * 合作方借款流水
     * 合作方内部借款申请单号
     */
    @NotBlank(message = "合作方借款流水必填")
    private String partnerLoanNo;

    /**
     * 还款类型
     * 1 按期还款
     * 2 提前结清
     * 3 按金额还款
     * 按期还款时，需合作方自行计算还款期次。用户无法在前端选择特定期次还款
     */
    @NotBlank(message = "还款类型必填")
    private String repayType;

    /**
     * 还款时间
     * 格式： yyyyMMddHHmmss
     */
    @NotBlank(message = "还款时间必填")
    private String repayTime;

    /**
     * 还款金额
     * 按金额还款时有值,其他还款类 型没有还款金额
     */
    private String repayAmt;
}
