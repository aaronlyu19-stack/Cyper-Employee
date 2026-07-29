package cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YzfRepaySubmitRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 3652560783141686356L;

    @NotBlank(message="第三方用户id不能为空")
    private String userId;

    @NotBlank(message="第三方订单号不能为空")
    private String thirdOrderNo;

    @NotBlank(message="还款id不能为空")
    private String repaymentId;

    @NotBlank(message="还款来源不能为空")
    private String repayFrom;

    @NotBlank(message="还款期数不能为空")
    private String periodNos;

    private String cardNo;

    @NotBlank(message="还款授权码不能为空")
    private String authCode;

    private String deductSeqNo;

    private String extInfo;

}
