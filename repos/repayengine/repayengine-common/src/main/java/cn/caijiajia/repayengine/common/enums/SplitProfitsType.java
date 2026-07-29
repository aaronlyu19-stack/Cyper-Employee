package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * 分账方式
 *
 * @author: wuqingwu
 * @create: 2025/05/28 18:22
 */
public enum SplitProfitsType {
    /**
     * 三方分账
     */
    THIRD_PARTY("三方分账"),
    /**
     * 四方分账
     */
    FOUR_PARTY("四方分账");

    @Getter
    private String caption;

    SplitProfitsType(String caption) {
        this.caption = caption;
    }
}
