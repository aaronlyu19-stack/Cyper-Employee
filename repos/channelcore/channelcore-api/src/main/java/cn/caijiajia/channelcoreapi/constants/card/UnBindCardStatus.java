package cn.caijiajia.channelcoreapi.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 解绑卡状态
 *
 * @author 黄士民
 * @date 2025/2/13 10:37
 */
@Getter
@AllArgsConstructor
public enum UnBindCardStatus {

    /**
     * 成功
     */
    S("成功"),
    F("失败"),
    P("处理中"),


    ;

    private String desc;
}
