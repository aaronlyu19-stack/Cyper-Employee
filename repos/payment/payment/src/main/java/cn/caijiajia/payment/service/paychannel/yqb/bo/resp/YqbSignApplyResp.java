package cn.caijiajia.payment.service.paychannel.yqb.bo.resp;

import cn.caijiajia.payment.service.paychannel.yqb.bo.base.YqbSignBaseResp;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 平安付互联网收单系统
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class YqbSignApplyResp extends YqbSignBaseResp {

    /**
     * 是否需要验证短信「原生」
     */
    private String needSendSMS;
    /**
     * 是否需要验证短信「处理后」
     * 该值为null，则表明平安付返回异常信息
     */
    private Boolean sendVcode;
    /**
     * 令牌号
     */
    private String traceNo;
    /**
     * 卡Id
     */
    private String bankId;

    private String merchantId;
}
