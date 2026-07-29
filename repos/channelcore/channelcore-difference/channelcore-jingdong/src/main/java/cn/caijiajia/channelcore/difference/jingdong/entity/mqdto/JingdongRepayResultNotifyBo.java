package cn.caijiajia.channelcore.difference.jingdong.entity.mqdto;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongRepayResultNotifyBo extends JingdongRequestBody {
    private static final long serialVersionUID = 6581838436543314468L;
    /**还款单号 */
    private String repaymentNo;

    /**退款单号 */
    private String refundNo;

    /**原还款单号 */
    private String origRepaymentNo;

    /**交易流水号 */
    private String tradeNo;

    /**交易类型 */
    private String tradeType;

    /**交易状态 */
    private String tradeStatus;

    /**业务处理编码 */
    private String bizCode;

    /**业务处理描述 */
    private String bizMsg;

    /**交易金额 */
    private Integer tradeAmt;

    /**交易完成时间 */
    private String tradeFinishTime;

    /** 交易备注*/
    private String tradeMark;

    /**拓展信息 */
    private String extendedInfo;

}
