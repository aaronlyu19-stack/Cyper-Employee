package cn.caijiajia.channelcore.difference.tcfq.entity.notify;

import cn.caijiajia.channelcore.difference.tcfq.constants.repay.RepayNotifyStatusEnum;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import lombok.*;

import java.util.Date;

/**
 * <pre>
 * 还款结果回调
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TcfqRepayResultNotify extends RestFulRequestBody {

    private static final long serialVersionUID = -652155096624545555L;
    /**
     * 还款状态
     * APPROVIN ：审核中， APPROVA UCCESS： 核成功 APPROVA AIL：审核 败
     * @see RepayNotifyStatusEnum
     **/
    private String repayStatus;
    /**
     * 结果描述
     **/
    private String resultDesc;
    /**
     * 合作方用户ID
     */
    private String customerId;
    /**
     * 还款流水号
     */
    private String repayReqNo;
    /**
     * 借款订单号
     */
    private String creditUseReqNo;
    /**
     * 还款类型
     */
    private String repayType;
    /**
     * 还款时间
     */
    private Date repayDate;

}
