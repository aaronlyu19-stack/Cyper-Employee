package cn.caijiajia.customercenter.base.enums;

import java.util.Arrays;
import java.util.List;

/**
 * 卡操作类型
 */
public enum CardChangeTypeEnum {
    CHANGE_MOBILE("变更手机号"),
    CHANGE_REPAYMENT_DAY("变更信用卡还款日"),
    CARD_DELETE("卡删除"),
    BIND("绑定"),
    UNBIND("解绑"),
    ADD_BIND_CHANNEL("新增渠道(by cardid更新卡数据)"),
    CARD_VERIFY("ADD_BIND_CHANNEL情况下，channel不变"),
    REMOVE_BIND_CHANNEL("移除渠道（by cardid更新卡数据）"),
    DEFAULT_CARD_SET("默认卡信息设置"),
    CARD_REAL_NAME("卡信息实名"),

    /**
     * 使用OTHER请先找卡负责人确认
     */
    OTHER("其他");
    private final String desc;

    public static final List<String> cardBindOrUnbindTypes = Arrays.asList(CardChangeTypeEnum.BIND.name(), CardChangeTypeEnum.UNBIND.name(), CardChangeTypeEnum.ADD_BIND_CHANNEL.name(), CardChangeTypeEnum.REMOVE_BIND_CHANNEL.name());

    /**
     * 卡绑定或者解绑更新卡数据接受的操作类型
     */
    public static final List<String> cardPreBindOrUnbindTypes = Arrays.asList(CardChangeTypeEnum.BIND.name(), CardChangeTypeEnum.UNBIND.name());

    /**
     * by cardid更新卡数据接受的操作类型
     */
    public static final List<String> putCardInfoTypes = Arrays.asList(CardChangeTypeEnum.ADD_BIND_CHANNEL.name(), CardChangeTypeEnum.REMOVE_BIND_CHANNEL.name(), CardChangeTypeEnum.CHANGE_REPAYMENT_DAY.name());

    /**
     * 变更绑定渠道操作类型
     */
    public static final List<String> changeChannelTypes = Arrays.asList(CardChangeTypeEnum.ADD_BIND_CHANNEL.name(), CardChangeTypeEnum.REMOVE_BIND_CHANNEL.name());

    CardChangeTypeEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 判断是否属于枚举
     *
     * @param value 操作类型
     * @return true/false
     */
    public static boolean isValid(String value) {
        for (CardChangeTypeEnum cardChangeTypeEnum : CardChangeTypeEnum.values()) {
            if (cardChangeTypeEnum.name().equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否是绑定/解绑操作类型
     *
     * @param type 操作类型
     * @return true/false
     */
    public static boolean cardPreBindOrUnbindTypesValid(String type) {
        return cardPreBindOrUnbindTypes.contains(type);
    }

    /**
     * by cardId修改卡信息接受的操作类型
     *
     * @param type 操作类型
     * @return true/false
     */
    public static boolean putCardInfoTypesValid(String type) {
        return putCardInfoTypes.contains(type);
    }
}
