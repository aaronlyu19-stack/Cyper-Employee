package cn.caijiajia.hbloandeal.common.resp;

import lombok.*;

/**
 * 签约支付发送动码响应
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SignPaymentSendResp {

    // 动码流水
    private String seqNo;
    // 手机号
    private String mobile;
    // 资方
    private String assertBank;
    // 是否已签约
    private Boolean signStatus;
}
