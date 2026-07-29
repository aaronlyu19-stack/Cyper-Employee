package cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AqyRepayQueryResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 415309528067340208L;
    private String userId;
    /**
     * 订单号
     */
    private String thirdOrderNo;
    /**
     * 还款流水号
     */
    private String repaySerial;
    /**
     * 还款类型
     * 1：正常还款、2：提前结清
     */
    private Integer repayType;
    /**
     * 还款完成时间
     */
    private Long repayTime;
    /**
     * 还款来源
     */
    private String repayFrom;

    /**
     * 还款结果
     */
    private RepayInfo repayInfo;

}
