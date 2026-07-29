package cn.caijiajia.customercenter.base.enums;

import lombok.Getter;

/**
 * 事件类型
 *
 * @author 付晓飞
 * @date 2024/12/12 10:59
 */
@Getter
public enum CardEventType {

    BIND_CARD("绑卡/预绑卡"),
    CHANGE_CARD_MOBILE("变更银行卡手机号"),
    DELETE_CARDS("删除所有卡信息"),
    UPDATE_CARD("更新卡信息"),
    DEFAULT_CARD("设置默认卡"),
    REMOVE_BIND_RELATION("解绑卡绑定关系"),
    ;

    CardEventType(String desc) {
        this.desc = desc;
    }

    /**
     * 描述
     */
    private final String desc;



}
