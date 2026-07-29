package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * @description: 入账单同步状态
 * @author: wuqingwu
 * @create: 2024/04/09 19:45
 */
public enum IncomeBillSynchStatusEnum {
    INIT("待同步"),
    SYNCH_SUCCESS("同步成功"),
    SYNCH_FAILED("同步失败"),
    ABORTED("已作废");

    @Getter
    private String caption;

    IncomeBillSynchStatusEnum (String caption) {
        this.caption = caption;
    }
}
