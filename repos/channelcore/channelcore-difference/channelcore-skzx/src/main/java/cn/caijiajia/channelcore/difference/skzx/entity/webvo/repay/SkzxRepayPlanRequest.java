package cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * @author wuxiaoxing
 * @date 2022/11/4 16:31
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxRepayPlanRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -1942448123543704309L;
    /**
     * 用户 ID
     * 智信引擎分配的合作方用户 ID
     */
    @NotBlank(message = "用户ID必填")
    private String userId;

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

}
