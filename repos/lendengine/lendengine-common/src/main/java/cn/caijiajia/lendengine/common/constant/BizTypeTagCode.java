package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 业务类型标签代码枚举类
 * <p>
 * 该枚举定义了系统中各种业务类型的标签，用于标识不同的业务场景和功能模块。
 * 每个枚举值包含一个标签代码(tag)和对应的中文描述(caption)。
 * 提供了对标签字符串的增删查操作方法，便于业务逻辑中对标签进行处理。
 * </p>
 *
 * @author limingliang
 */
public enum BizTypeTagCode {

    /**
     * 随借随还标签 - 当前版本
     */
    REPAY_ANY("REPAY_ANY", "随借随还"),

    /**
     * 随借随还标签 - 原始版本
     */
    ANY_REPAY("REPAY_ANY", "随借随还(原)"),

    /**
     * 极速借款标签
     */
    QUICK_LEND("QUICK_LEND", "极速借款"),

    /**
     * 极速借款-风险消息标签
     */
    QUICK_LEND_V2("QUICK_LEND_V2", "极速借款-风险消息"),

    /**
     * 极速借款-借款结果消息标签
     */
    QUICK_LEND_V3("QUICK_LEND_V3", "极速借款-借款结果消息"),

    /**
     * 极速借款-还款触发标签
     */
    QUICK_LEND_V4("QUICK_LEND_V4", "极速借款-还款触发"),

    /**
     * 借款倒计时标签
     */
    TIMED_LEND("TIMED_LEND", "借款倒计时"),

    /**
     * 灵活还款标签
     */
    FREE_REPAY("FREE_REPAY", "灵活还款"),

    /**
     * 电销借款标签
     */
    CALLBOX("CALLBOX", "电销借款"),

    /**
     * 分期还款标签
     */
    PLAN_REPAY("PLAN_REPAY", "分期还款"),

    /**
     * 降额通过
     */
    REDUCE_ABLE("REDUCE_ABLE", "可降额"),

    /**
     * 降额借款标签
     */
    REDUCE_LEND("REDUCE_LEND", "降额借款"),

    /**
     * 轻资产账户未开户
     */
    LIGHT_ACCOUNT_MISSING("LIGHT_ACCOUNT_MISSING", "轻资产账户未开户"),

    /**
     * 使用权益
     */
    USED_EQUITY("USED_EQUITY", "使用权益"),

    /**
     * 连续借款
     */
    CONTINUE_LEND("CONTINUE_LEND", "连续借款"),
    ;

    @Getter
    private final String tag;

    @Getter
    private final String caption;

    /**
     * 构造函数
     *
     * @param tag     标签代码
     * @param caption 标签中文描述
     */
    BizTypeTagCode(String tag, String caption) {
        this.tag = tag;
        this.caption = caption;
    }

    /**
     * 检查标签字符串中是否包含灵活还款标签
     *
     * @param tags 以逗号分隔的标签字符串
     * @return 如果包含灵活还款标签返回true，否则返回false
     */
    public static boolean hasFreeRepayTag(String tags) {
        return hasTag(tags, FREE_REPAY.tag);
    }

    /**
     * 是否包含「随借随还」标签
     *
     * @param tags 以逗号分隔的标签字符串
     * @return 如果包含随借随还标签返回true，否则返回false
     */
    public static boolean hasRepayAnyTag(String tags) {
        return hasTag(tags, REPAY_ANY.tag);
    }

    /**
     * 检查标签字符串中是否包含可降额标签
     *
     * @param tags 以逗号分隔的标签字符串
     * @return 如果包含可降额标签返回true，否则返回false
     */
    public static boolean hasReduceAble(String tags) {
        return hasTag(tags, REDUCE_ABLE.tag);
    }

    /**
     * 检查标签字符串中是否包含降额借款标签
     *
     * @param tags 以逗号分隔的标签字符串
     * @return 如果包含降额借款标签返回true，否则返回false
     */
    public static boolean hasReduceLend(String tags) {
        return hasTag(tags, REDUCE_LEND.tag);
    }

    /**
     * 检查标签字符串中是否包含使用权益标签
     *
     * @param tags 以逗号分隔的标签字符串
     * @return 如果包含使用权益标签返回true，否则返回false
     */
    public static boolean hasUsedEquity(String tags) {
        return hasTag(tags, USED_EQUITY.tag);
    }

    /**
     * 在标签字符串中添加降额借款标签
     *
     * @param tag 原始标签字符串
     * @return 添加降额借款标签后的标签字符串
     */
    public static String addReduceLend(String tag) {
        if (hasTag(tag, REDUCE_LEND.tag)) {
            return tag;
        }
        return tag + "," + REDUCE_LEND.tag;
    }

    /**
     * 检查标签字符串中是否包含指定标签
     *
     * @param tags    以逗号分隔的标签字符串
     * @param tagName 要检查的标签名称
     * @return 如果包含指定标签返回true，否则返回false
     */
    private static boolean hasTag(String tags, String tagName) {
        if (!hasContent(tags)) {
            return false;
        }
        for (String tag : tags.split(",")) {
            if (tagName.equals(tag)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查字符串内容是否非空
     *
     * @param content 待检查的字符串
     * @return 如果字符串非空返回true，否则返回false
     */
    private static boolean hasContent(String content) {
        return content != null && !content.trim().isEmpty();
    }

    /**
     * 从标签字符串中移除可降额标签
     *
     * @param tags 原始标签字符串
     * @return 移除可降额标签后的标签字符串
     */
    public static String removeReduceAble(String tags) {
        return removeTag(tags, REDUCE_ABLE.tag);
    }

    /**
     * 从标签字符串中移除指定标签
     *
     * @param tags    原始标签字符串
     * @param tagName 要移除的标签名称
     * @return 移除指定标签后的标签字符串
     */
    private static String removeTag(String tags, String tagName) {
        if (!hasTag(tags, tagName)) {
            return tags;
        }
        List<String> tagList = new ArrayList<>(Arrays.asList(tags.split(",")));
        tagList.remove(tagName);
        return String.join(",", tagList);
    }

}
