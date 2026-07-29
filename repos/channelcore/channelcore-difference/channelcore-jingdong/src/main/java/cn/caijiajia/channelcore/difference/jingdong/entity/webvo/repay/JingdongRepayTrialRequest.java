package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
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
public class JingdongRepayTrialRequest extends JingdongRequestBody {
    private static final long serialVersionUID = 6253948126009560003L;

    /**用户 ID */
    private String userId;

    /**提现单号 */
    @NotBlank(message = "提现单号不能为空")
    private String paymentNo;

    /**还款期数
     * “,”分割，示例:1,2,3 任意金额还款:传递 0 结清还款:传递 9999
     * */
    @NotBlank(message = "还款期数不能为空")
    private String period;

    /**还款类型
     * ADVANCE 提前还款
     * SETTLE 结清还款 还款期数传递:9999
     * NORMAL 正常还款  还款日当日还款
     * OVERDUE 逾期还款 只要有逾期就是逾期还款
     * PARTPAY 部分还款 还款期数传递:0
     * */
    @NotBlank(message = "还款类型不能为空")
    private String repaymentType;

    /**还款金额 */
    private Integer repaymentAmount;

    /**收款类型
     * WITHHOLD 自动代扣
     * REPAYMENT 主动还款
     * */
    @NotBlank(message = "收款类型不能为空")
    private String type;
}
