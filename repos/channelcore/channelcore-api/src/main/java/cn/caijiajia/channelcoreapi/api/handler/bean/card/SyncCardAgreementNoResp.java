package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.card.BindCardStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 绑卡申请-同步代扣协议返回
 *
 * @author 黄士民
 * @date 2025/2/14 16:04
 */
@Getter
@Setter
@Accessors(chain = true)
public class SyncCardAgreementNoResp extends BaseResp {

    private static final long serialVersionUID = 6659977552110690012L;
    /**
     * 绑卡流水号
     */
    private String channelBindCardSerial;

    /**
     * 绑卡状态
     */
    private BindCardStatus bindStatus;
}
