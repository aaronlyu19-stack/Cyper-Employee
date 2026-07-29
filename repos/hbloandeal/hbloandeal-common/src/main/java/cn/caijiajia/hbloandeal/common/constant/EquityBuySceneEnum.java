package cn.caijiajia.hbloandeal.common.constant;

import lombok.Getter;

/**
 * 权益购买场景枚举
 *
 * @author: 黄昊
 * @date: 2025/7/17 1:58 PM
 */
@Getter
public enum EquityBuySceneEnum {

    LEND_TYING("借款搭售"), RE_CALL("召回购买"),HOME_PAGE_POP_UP("首页弹窗购买");

    private final String desc;

    EquityBuySceneEnum(String desc) {
        this.desc = desc;
    }

}
