package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay;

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
public class JingdongRepayResultToAssetRequest extends JingdongRequestBody {
    private static final long serialVersionUID = 665252545498866001L;

    /**用户ID */
    private String userId;

    /**提现单号 */
    private String paymentNo;

    /**平台还款单号*/
    private String repaymentNo;

    /**还款状态*/
    private String repaymentStatus;

    /**还款时间 */
    private String repaymentDealTime;

    /**确认还款日期 */
    private String mhtRepaymentDate;

    /**还款金额*/
    private Integer repaymentAmount;

    /**还款期数*/
    private String repaymentPeriod;

    /**还款类型*/
    private String repaymentType;

    /**回调地址*/
    private String notifyUrl;

    /**收款类型*/
    private String type;


}
