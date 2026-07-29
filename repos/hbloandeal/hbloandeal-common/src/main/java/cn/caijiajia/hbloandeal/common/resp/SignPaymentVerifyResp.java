package cn.caijiajia.hbloandeal.common.resp;

import lombok.*;

/**
 * 签约支付校验动码响应
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SignPaymentVerifyResp {

    // 是否继续签约
    private Boolean needSend;

}
