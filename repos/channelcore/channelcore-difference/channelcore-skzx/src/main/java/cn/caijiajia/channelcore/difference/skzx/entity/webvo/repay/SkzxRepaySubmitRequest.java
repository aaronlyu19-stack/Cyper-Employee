package cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.BankCardInfo;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 14:59
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxRepaySubmitRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -5140298447142566875L;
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
     * 按期还款时，需合作方自行计算 还款期次。用户无法在前端选择 特定期次还款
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

    /**
     * 合作方代扣 标识
     * Y:合作方扣款
     * N:合作方不扣款， 由智信引擎代扣
     */
    @NotBlank(message = "合作方代扣标识必填")
    private String withholdFlag;

    /**
     * 银行卡信息
     */
    @NotNull(message = "银行卡信息必填")
    @Valid
    private BankCardInfo bankCardInfo;
}
