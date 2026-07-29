package cn.caijiajia.payment.service.paychannel.yqb.bo.req;

import cn.caijiajia.payment.service.paychannel.yqb.bo.base.YqbSignBaseReq;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 平安壹钱包协议支付签约短信验证
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class YqbSignSmsReq extends YqbSignBaseReq {
    /**
     * 短信验证令牌号
     */
    private String traceNo;
    /**
     * 验证码
     */
    private String verifyCode;
    /**
     * 平安付会员号
     */
    private String customerPAFId;
}
