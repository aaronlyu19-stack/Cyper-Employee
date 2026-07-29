package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 代客结清请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongSettleAdvanceRequest extends JingdongRequestBody {
    private static final long serialVersionUID = -8034850217405874786L;
    @NotBlank(message = "‘用户ID’必填")
    private String userId;
    @NotBlank(message = "‘申请单号’必填")
    private String applyNo;
    @NotBlank(message = "‘提现单号’必填")
    private String paymentNo;
}
