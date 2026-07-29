package cn.caijiajia.repayengine.service.clearing.repository.constant;

import lombok.Getter;

/**
 * @author limingliang
 */
public enum ClaimStatusEnum {

    /**
     * claimStatusEnum
     */
    CLAIMED("已理赔"),
    UNCLAIMED("未理赔");

    @Getter
    private final String caption;

    ClaimStatusEnum(String caption) {
        this.caption = caption;
    }
}
