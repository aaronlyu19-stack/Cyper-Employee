package cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.resp;

import cn.caijiajia.payment.service.paychannel.kuaiqianpay.constants.TradeStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-05-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractSignResp {
    /**
     * 令牌信息，签约接口的绑卡标识，签约短信 验证时需传入
     */
    private String token;

    private String respCode;

    private String respMsg;

    private TradeStatus status;

    private String merchantId;
}
