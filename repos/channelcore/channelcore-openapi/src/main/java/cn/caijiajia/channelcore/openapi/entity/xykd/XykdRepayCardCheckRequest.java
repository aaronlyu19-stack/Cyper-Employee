package cn.caijiajia.channelcore.openapi.entity.xykd;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * 还款支付前签约校验
 *
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class XykdRepayCardCheckRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -169039133284573016L;
    /**
     * 唯一借款订单号
     */
    private String loanOrderId;

    /**
     * 小赢用户标识
     */
    private String xyUserId;

    /**
     * 还款卡id
     */
    private String bankCardId;

    /**
     * 场景
     * 还款换卡：repayChange
     * 还款确认：repayConfirm
     */
    private String scene;

}
