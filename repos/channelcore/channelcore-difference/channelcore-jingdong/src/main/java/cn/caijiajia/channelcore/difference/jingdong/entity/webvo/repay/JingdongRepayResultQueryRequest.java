package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongRepayResultQueryRequest extends JingdongRequestBody {
    private static final long serialVersionUID = 6253948126009560001L;

    @NotBlank(message = "提现单号不能为空")
    private String paymentNo;

    @NotBlank(message = "平台还款单号不能为空")
    private String repaymentNo;

    /**退款单号 */
    private String refundNo;

    /**原还款单 号 */
    private String origRepaymentNo;

    /**用户 ID */
    private String userId;

    /**
     * 支付:PAY
     * 退款:REFUNDs
     * */
    @NotBlank(message = "交易类型不能为空")
    private String tradeType;

//    @NotBlank(message = "交易时间不能为空")
    private String tradeTime;

}
