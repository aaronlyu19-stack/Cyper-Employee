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
public class ContractVerifyResp {

    /**
     * 支付标记，绑卡完成后，快钱会返回该值，商户系统需保存该值，再次消费时与 uid 作为匹配条件进行消费
     */
    private String payToken;

    private String respCode;

    private String respMsg;

    private TradeStatus status;
}
