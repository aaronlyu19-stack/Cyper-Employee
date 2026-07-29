package cn.caijiajia.channelcoreapi.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 卡操作记录枚举
 *
 * @author 黄士民
 * @date 2025/2/18 17:15
 */
@Getter
@AllArgsConstructor
public enum CardOperationEnum {
    /**
     * 解绑卡
     */
    DELETE("解绑卡"),

    SET_LEND_DEFAULT("设置借款默认卡"),

    SET_REPAY_DEFAULT("设置还款默认卡");

    private String desc;
}
