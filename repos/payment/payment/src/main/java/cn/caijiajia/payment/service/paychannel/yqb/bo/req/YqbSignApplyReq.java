package cn.caijiajia.payment.service.paychannel.yqb.bo.req;

import cn.caijiajia.payment.service.paychannel.yqb.bo.base.YqbSignBaseReq;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 平安壹钱包协议支付签约
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class YqbSignApplyReq extends YqbSignBaseReq {
    /**
     * 平安付会员号
     */
    private String customerPAFId;
    /**
     * 银行编码
     */
    private String bankShort;
}
