package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.card.BindCardStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 绑卡响应结果
 *
 * @author 黄士民
 * @date 2025/1/18 15:34
 */
@Getter
@Setter
@Accessors(chain = true)
public class BindCardResp extends BaseResp {

    private static final long serialVersionUID = 6262904718515988314L;
    /**
     * 绑卡流水号
     */
    private String channelBindCardSerial;

    /**
     * 绑卡状态
     */
    private BindCardStatus bindStatus;

    /**
     * 绑卡短信流水号
     * 绑卡成功时返回，签约时传回
     */
    private String transSerial;

}
