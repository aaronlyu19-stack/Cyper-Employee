package cn.caijiajia.hbloandeal.common.resp;

import cn.caijiajia.tradeorder.common.resp.trade.TradeSubmitResp;
import lombok.*;

/**
 * @author shehong
 * @date 2019/12/27
 */

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayExecuteResult {

    private TradeSubmitResp tradeSubmitResp;

    private String repayLogId;

    private String repayMethod;
}
