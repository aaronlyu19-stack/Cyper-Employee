package cn.caijiajia.channelcoreapi.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 绑卡申请状态
 * @author 黄士民
 * @date 2025/2/12 15:40
 */
@Getter
@AllArgsConstructor
public enum BindCardStatus {

    /**
     * 成功
     */
    S("绑卡短信发送成功"),
    F("绑卡失败"),
    P("绑卡处理中"),


    ;

    private final String desc;
}
