package cn.caijiajia.channelcore.difference.tcfq.entity.notify;

import cn.caijiajia.channelcore.difference.tcfq.constants.loan.LoanStatusEnum;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @date 2022/11/8 20:26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqLoanStatusNotify extends RestFulRequestBody {
    private static final long serialVersionUID = 5069297170177704421L;

    /**
     * 订单编号
     * 与机构交互唯一订单号
     */
    private String thirdOrderNo;
    /**
     * 状态
     * @see LoanStatusEnum
     */
    private String orderStatus;
    /**
     * 合作方用户ID
     */
    private String userId;

}
