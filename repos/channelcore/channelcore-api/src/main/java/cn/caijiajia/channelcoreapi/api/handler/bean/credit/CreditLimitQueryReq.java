package cn.caijiajia.channelcoreapi.api.handler.bean.credit;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * @author xiayu
 * @date 2024/12/27 11:15
 */
@Getter
@Setter
@Accessors(chain = true)
public class CreditLimitQueryReq extends BaseReq {

    private static final long serialVersionUID = 3699351953742310972L;
    /**
     * 渠道进件流水号
     */
    private String channelCreditSerial;
}
