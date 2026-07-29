package cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerReservedSms {
    /**
     * 平安付会员号
     */
    private String customerPAFId;
    /**
     * 令牌号
     */
    private String traceNo;
    /**
     * 验证码
     */
    private String verifyCode;
}
