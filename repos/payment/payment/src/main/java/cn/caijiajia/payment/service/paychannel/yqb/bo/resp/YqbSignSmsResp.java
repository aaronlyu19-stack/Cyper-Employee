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
public class YqbSignSmsResp extends YqbSignBaseResp {
    /**
     * 已绑卡Id
     */
    private String bankId;
}
