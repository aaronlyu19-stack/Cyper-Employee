package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongRepayResultQueryResponse extends JingdongBizInfo {
    private static final long serialVersionUID = 6253948126009563628L;
//    /** 业务处理编码*/
//    private String bizCode="00000";
//
//    /** 业务处理描述*/
//    private String bizMsg="成功";

    /**退款单号 */
    private String repaymentNo;

    /**退款单号 */
    private String refundNo;

    /**原还款单 号 */
    private String origRepaymentNo;

    /**交易流水号 */
    private String tradeNo;

    /**交易类型
     * 支付:PAY
     * 退款:REFUNDs
     * */
    private String tradeType;

    /**交易状态
     * 成功:SUCCESS
     * 失败:FAILURE
     * 处理中: PROCESSING
     *
     * */
    private String tradeStatus;

    /**交易金额 */
    private Integer tradeAmt;

    /**交易完成时间 */
    private String tradeFinishTime;

    /**交易备注 */
    private String tradeMark;

    /**拓展信息 */
    private String extendedInfo;

}
