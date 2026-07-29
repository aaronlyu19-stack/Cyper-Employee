package cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 15:16
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxRepayQueryRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -962078988933369143L;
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
}
