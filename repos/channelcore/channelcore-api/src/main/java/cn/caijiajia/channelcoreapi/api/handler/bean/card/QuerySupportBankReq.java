package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 支持银行卡列表查询请求
 *
 * @author 黄士民
 * @date 2025/2/14 13:48
 */
@Getter
@Setter
@Accessors(chain = true)
public class QuerySupportBankReq extends BaseReq {

    private static final long serialVersionUID = -3938597370868790967L;
    /**
     * 授信流水号
     */
    private String channelCreditSerial;
}
