package cn.caijiajia.channelcoreapi.api.handler.bean.card;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 绑卡签约返回结果
 *
 * @author 黄士民
 * @date 2025/1/18 18:03
 */
@Getter
@Setter
@Accessors(chain = true)
public class BindCardConfirmResp extends BaseResp {

    private static final long serialVersionUID = 4481432378373108309L;
    /**
     * 绑卡流水号
     */
    private String channelBindCardSerial;

    /**
     * 验证流水号
     */
    private String transSerial;

    /**
     * 签约状态
     */
    private SignStatus signStatus;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 绑卡场景
     */
    private BindCardScene bindCardScene;

    /**
     * 银行卡号
     */
    private String bankCardNo;

}
