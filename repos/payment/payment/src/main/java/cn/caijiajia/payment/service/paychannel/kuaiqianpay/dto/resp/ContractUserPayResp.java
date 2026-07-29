package cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.resp;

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
public class ContractUserPayResp {

    /**
     * 快钱交易号
     */
    private String refNumber;

    private String respCode;

    private String respMsg;
}
