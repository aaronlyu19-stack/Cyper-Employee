package cn.caijiajia.channelcore.difference.tcfq.entity.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * <pre>
 * 借款结果通知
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
public class TcfqLendResultNotify extends RestFulRequestBody {

    private static final long serialVersionUID = -8557450000664156746L;
    /**
     * 借款订单号
     */
    private String creditUseReqNo;
    /**
     * 客⼾ID
     */
    private String customerId;
    /**
     * ⽤信状态
     * APPROVING ：审核中， APPROVAL_S UCCESS：审 核失败 APPROVAL_F AIL：审核失 败
     */
    private String creditUseStatus;
    /**
     * 结果描述
     **/
    private String resultDesc;
    /**
     * 资⽅代码
     **/
    private String funderCode;
    /**
     * 资⽅名称
     **/
    private String funderName;
    /**
     * 年化利率
     */
    private BigDecimal interestRate;


}
