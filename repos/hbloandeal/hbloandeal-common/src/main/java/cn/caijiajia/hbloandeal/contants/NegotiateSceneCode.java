package cn.caijiajia.hbloandeal.contants;

import lombok.Getter;

/**
 * 功能描述： 协商展期/减免场景码
 *
 * @author chenyeting
 * @date 2023/12/14 3:51 下午
 */

public enum NegotiateSceneCode {
    NEGOTIATE_REDUCTION("协商减免"),
    NEGOTIATE_REPAY("协商还款展期");
    @Getter
    private final String caption;


    NegotiateSceneCode(String caption) {
        this.caption = caption;
    }
}
