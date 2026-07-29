package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongRepayQueryRequest extends JingdongRequestBody {
    private static final long serialVersionUID = 1253948126009563628L;

    @NotBlank(message = "提现单号不能为空")
    private String paymentNo;

    @NotBlank(message = "平台还款单号不能为空")
    private String repaymentNo;

    private String userId;
}
